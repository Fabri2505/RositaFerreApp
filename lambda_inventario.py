import json
import os
import re
from datetime import datetime
from decimal import Decimal, InvalidOperation

import boto3
from boto3.dynamodb.conditions import Attr

dynamodb = boto3.resource('dynamodb')
TABLA = os.environ.get('TABLA_PRODUCTOS', 'Rosita_Productos')
tabla_productos = dynamodb.Table(TABLA)
cliente = dynamodb.meta.client
STOCK_MINIMO = int(os.environ.get('STOCK_MINIMO', '30'))
ETIQUETAS_STOCK = {"Agotado", "Stock Bajo", "Disponible"}


# ----------------------------------------------------------------- respuesta
def decimal_default(obj):
    if isinstance(obj, Decimal):
        return int(obj) if obj % 1 == 0 else float(obj)
    raise TypeError


def responder(status_code, success, data=None, message=""):
    return {
        "statusCode": status_code,
        "headers": {
            "Content-Type": "application/json",
            "Access-Control-Allow-Origin": "*",
            "Access-Control-Allow-Methods": "GET,POST,PUT,PATCH,DELETE,OPTIONS",
            "Access-Control-Allow-Headers": "Content-Type,Authorization"
        },
        "body": json.dumps({
            "success": success,
            "data": data if data is not None else {},
            "message": message,
            "timestamp": datetime.utcnow().isoformat()
        }, default=decimal_default, ensure_ascii=False)
    }


class ErrorApi(Exception):
    def __init__(self, status, mensaje, data=None):
        super().__init__(mensaje)
        self.status = status
        self.mensaje = mensaje
        self.data = data


# ----------------------------------------------------------------- utilidades
def ruta_y_metodo(event):
    metodo = event.get('requestContext', {}).get('http', {}).get('method', '') or event.get('httpMethod', '')
    ruta = event.get('rawPath', '') or event.get('path', '')
    stage = event.get('requestContext', {}).get('stage', '')
    if stage and stage != '$default' and ruta.startswith(f'/{stage}/'):
        ruta = ruta[len(stage) + 1:]
    return metodo.upper(), ruta.rstrip('/') or '/'


def leer_body(event):
    try:
        data = json.loads(event.get('body') or '{}', parse_float=Decimal)
    except json.JSONDecodeError:
        raise ErrorApi(400, "El cuerpo no es un JSON válido")
    if not isinstance(data, dict):
        raise ErrorApi(400, "El cuerpo debe ser un objeto JSON")
    return data


def entero(valor, campo, permitir_negativo=False):
    try:
        n = int(Decimal(str(valor)))
    except (InvalidOperation, ValueError, TypeError):
        raise ErrorApi(400, f"{campo} debe ser un número entero")
    if n < 0 and not permitir_negativo:
        raise ErrorApi(400, f"{campo} no puede ser negativo")
    return n


def stock_de(p):
    try:
        return int(Decimal(str(p.get('stock', 0) or 0)))
    except InvalidOperation:
        return 0


def scan_todo(**kwargs):
    resp = tabla_productos.scan(**kwargs)
    items = resp.get('Items', [])
    while 'LastEvaluatedKey' in resp:
        resp = tabla_productos.scan(ExclusiveStartKey=resp['LastEvaluatedKey'], **kwargs)
        items.extend(resp.get('Items', []))
    return items


def buscar_producto(identificador):
    """id ("2") o SKU ("HER-001"). Usar el SKU desde la app evita el cruce de ids entre DatosCatalogo y DynamoDB."""
    identificador = str(identificador).strip()
    item = tabla_productos.get_item(Key={'id': identificador}).get('Item')
    if item:
        return item
    if not identificador.isdigit():
        encontrados = scan_todo(FilterExpression=Attr('sku').eq(identificador.upper()))
        if encontrados:
            return encontrados[0]
    return None


def estado_de(stock):
    # Mismos cortes que la app: 0 = Agotado, 1..29 = Stock Bajo, >= 30 = Disponible
    if stock <= 0:
        return 'AGOTADO'
    if stock < STOCK_MINIMO:
        return 'STOCK_BAJO'
    return 'DISPONIBLE'


def a_inventario(p):
    stock = stock_de(p)
    estado = estado_de(stock)
    return {
        'id': str(p.get('id', '')),
        'sku': str(p.get('sku', '')),
        'nombre': str(p.get('nombre', '')),
        'categoria': str(p.get('categoria', '')),
        'marca': str(p.get('marca', '')),
        'stock': stock,
        'stockMinimo': STOCK_MINIMO,
        'estado': estado,                                   # AGOTADO | STOCK_BAJO | DISPONIBLE
        'estadoTexto': {'AGOTADO': 'Agotado', 'STOCK_BAJO': 'Stock Bajo', 'DISPONIBLE': 'Disponible'}[estado],
        'disponible': stock > 0,
        'mensaje': 'Sin stock disponible' if stock <= 0 else
                   (f'¡Últimas {stock} unidades!' if stock < STOCK_MINIMO else f'Stock disponible: {stock} unidades'),
    }


def etiquetas_por_stock(item, stock):
    """Igual que lambda_productos / PantallaAdminInventario."""
    actual = str(item.get('etiqueta', '') or '')
    comercial = item.get('etiquetaComercial') or (actual if actual not in ETIQUETAS_STOCK else '')
    if stock == 0:
        return 'Agotado', 'Agotado', comercial
    if stock < STOCK_MINIMO:
        return 'Stock Bajo', f'Stock: {stock} und', comercial
    return comercial or 'Disponible', f'Stock: {stock} und', comercial


def leer_items(b):
    items = b.get('items')
    if not isinstance(items, list) or not items:
        raise ErrorApi(400, "Envía items: [{\"id\": \"2\", \"cantidad\": 1}]")
    if len(items) > 50:
        raise ErrorApi(400, "Máximo 50 productos por solicitud")
    agrupado = {}
    for it in items:
        if not isinstance(it, dict):
            raise ErrorApi(400, "Cada item debe ser un objeto")
        ident = it.get('id') or it.get('productoId') or it.get('sku')
        if ident in (None, ''):
            raise ErrorApi(400, "Cada item necesita id o sku")
        cantidad = entero(it.get('cantidad', 1), 'cantidad')
        if cantidad < 1:
            raise ErrorApi(400, "cantidad debe ser al menos 1")
        agrupado[str(ident).strip()] = agrupado.get(str(ident).strip(), 0) + cantidad
    return agrupado


def verificar_items(agrupado):
    detalle, todo_ok = [], True
    for ident, cantidad in agrupado.items():
        p = buscar_producto(ident)
        if not p:
            detalle.append({'id': ident, 'sku': '', 'nombre': '', 'cantidadSolicitada': cantidad, 'stock': 0,
                            'alcanza': False, 'faltante': cantidad, 'mensaje': 'Producto no encontrado'})
            todo_ok = False
            continue
        stock = stock_de(p)
        alcanza = stock >= cantidad
        todo_ok = todo_ok and alcanza
        detalle.append({
            'id': str(p['id']), 'sku': str(p.get('sku', '')), 'nombre': str(p.get('nombre', '')),
            'cantidadSolicitada': cantidad, 'stock': stock, 'alcanza': alcanza,
            'faltante': 0 if alcanza else cantidad - stock,
            'mensaje': 'OK' if alcanza else (f'Solo quedan {stock} unidades' if stock > 0 else 'Producto agotado'),
            '_item': p,
        })
    return todo_ok, detalle


def sin_privados(detalle):
    return [{k: v for k, v in d.items() if not k.startswith('_')} for d in detalle]


# ----------------------------------------------------------------- rutas
def listar(event):
    q = event.get('queryStringParameters') or {}
    items = [a_inventario(p) for p in scan_todo()]
    resumen = {
        'total': len(items),
        'disponibles': sum(1 for i in items if i['estado'] == 'DISPONIBLE'),
        'stockBajo': sum(1 for i in items if i['estado'] == 'STOCK_BAJO'),
        'agotados': sum(1 for i in items if i['estado'] == 'AGOTADO'),
        'unidadesTotales': sum(i['stock'] for i in items),
        'stockMinimo': STOCK_MINIMO,
    }
    if q.get('categoria') and q['categoria'] != 'Todos':
        items = [i for i in items if i['categoria'] == q['categoria']]
    if q.get('estado'):
        items = [i for i in items if i['estado'] == q['estado'].upper()]
    texto = (q.get('q') or '').strip().lower()
    if texto:
        items = [i for i in items if texto in i['nombre'].lower() or texto in i['sku'].lower()]
    items.sort(key=lambda i: int(i['id']) if i['id'].isdigit() else 10 ** 9)
    return responder(200, True, {'items': items, 'nextKey': None, 'resumen': resumen})


def detalle(identificador):
    p = buscar_producto(identificador)
    if not p:
        raise ErrorApi(404, "Producto no encontrado")
    return responder(200, True, a_inventario(p))


def verificar(event):
    todo_ok, det = verificar_items(leer_items(leer_body(event)))
    msg = "Hay stock para todo el carrito" if todo_ok else "Algunos productos no tienen stock suficiente"
    return responder(200, True, {'disponible': todo_ok, 'items': sin_privados(det)}, msg)


def ajustar(identificador, event):
    p = buscar_producto(identificador)
    if not p:
        raise ErrorApi(404, "Producto no encontrado")
    b = leer_body(event)
    anterior = stock_de(p)
    if b.get('stock') is not None:
        nuevo = entero(b['stock'], 'stock')
    elif b.get('ajuste') is not None:
        nuevo = anterior + entero(b['ajuste'], 'ajuste', permitir_negativo=True)
        if nuevo < 0:
            raise ErrorApi(400, f"El ajuste dejaría stock negativo (stock actual: {anterior})")
    else:
        raise ErrorApi(400, "Envía 'stock' (valor final) o 'ajuste' (ej. 10 o -5)")

    etiqueta, detalle_extra, comercial = etiquetas_por_stock(p, nuevo)
    try:
        res = tabla_productos.update_item(
            Key={'id': p['id']},
            UpdateExpression='SET stock = :n, etiqueta = :e, detalleExtra = :d, etiquetaComercial = :c',
            # Evita pisar un cambio simultáneo (por ejemplo, una compra al mismo tiempo)
            ConditionExpression='attribute_exists(id) AND (stock = :anterior OR attribute_not_exists(stock))',
            ExpressionAttributeValues={':n': nuevo, ':e': etiqueta, ':d': detalle_extra, ':c': comercial, ':anterior': p.get('stock', 0)},
            ReturnValues='ALL_NEW',
        )
    except cliente.exceptions.ConditionalCheckFailedException:
        raise ErrorApi(409, "El stock cambió mientras lo editabas. Vuelve a cargar e intenta de nuevo")
    data = a_inventario(res['Attributes'])
    data.update({'stockAnterior': anterior, 'motivo': str(b.get('motivo', ''))})
    return responder(200, True, data, "Stock actualizado")


def descontar(event):
    """Al confirmar la compra: descuenta todo el carrito en una sola transacción.
    Si un producto no alcanza, no se descuenta nada y responde 409 con el detalle."""
    todo_ok, det = verificar_items(leer_items(leer_body(event)))
    if not todo_ok:
        raise ErrorApi(409, "Stock insuficiente para completar la compra", {'disponible': False, 'items': sin_privados(det)})

    operaciones = []
    for d in det:
        p, cant = d['_item'], d['cantidadSolicitada']
        nuevo = d['stock'] - cant
        etiqueta, detalle_extra, comercial = etiquetas_por_stock(p, nuevo)
        operaciones.append({'Update': {
            'TableName': TABLA, 'Key': {'id': p['id']},
            # Se fija el valor final con bloqueo optimista (stock = valor leído): funciona aunque el stock
            # se haya guardado como texto, y falla si otro cliente compró entre la lectura y la escritura.
            'UpdateExpression': 'SET stock = :n, etiqueta = :e, detalleExtra = :d, etiquetaComercial = :com',
            'ConditionExpression': 'stock = :anterior',
            'ExpressionAttributeValues': {':n': nuevo, ':anterior': p.get('stock', 0), ':e': etiqueta,
                                          ':d': detalle_extra, ':com': comercial},
        }})
    try:
        cliente.transact_write_items(TransactItems=operaciones)
    except cliente.exceptions.TransactionCanceledException:
        raise ErrorApi(409, "Otro cliente compró al mismo tiempo. Revisa tu carrito", {'disponible': False})

    actualizados = [{'id': d['id'], 'sku': d['sku'], 'nombre': d['nombre'], 'descontado': d['cantidadSolicitada'],
                     'stockRestante': d['stock'] - d['cantidadSolicitada']} for d in det]
    return responder(200, True, {'disponible': True, 'items': actualizados}, "Stock descontado")


# ----------------------------------------------------------------- router
def lambda_handler(event, context):
    try:
        metodo, ruta = ruta_y_metodo(event)
        if metodo == 'OPTIONS':
            return responder(200, True, None, "CORS OK")
        if metodo == 'GET' and ruta.endswith('/inventario'):
            return listar(event)
        if metodo == 'POST' and ruta.endswith('/inventario/verificar'):
            return verificar(event)
        if metodo == 'POST' and ruta.endswith('/inventario/descontar'):
            return descontar(event)
        m = re.search(r'/admin/inventario/([^/]+)$', ruta)
        if m and metodo == 'PATCH':
            return ajustar(m.group(1), event)
        m = re.search(r'/inventario/([^/]+)$', ruta)
        if m and metodo == 'GET':
            return detalle(m.group(1))
        return responder(404, False, None, f"Ruta no encontrada: {metodo} {ruta}")
    except ErrorApi as e:
        return responder(e.status, False, e.data, e.mensaje)
    except Exception as e:
        print('ERROR', repr(e))
        return responder(500, False, None, "Error interno del servidor")
