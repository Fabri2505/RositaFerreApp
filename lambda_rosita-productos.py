# ==================== LAMBDA DE PRODUCTOS (rosita-productos-lambda) ====================
"""
Lambda: rosita-productos  (REEMPLAZA a la versión actual, mismas rutas y mismo formato)
Tabla: Rosita_Productos (PK: id, String numérico "1", "2", ...)

Rutas (compatibles con ProductoApiService.kt):
  GET    /categorias
  GET    /productos                  ?categoria=  ?q=   (filtros opcionales, nuevos)
  GET    /productos/{id}             {id} acepta id ("2") o SKU ("HER-001")
  GET    /admin/productos
  GET    /admin/stock-critico
  POST   /admin/productos            crear
  PUT    /admin/productos/{id}       actualizar (parcial: no borra campos que no se envían)
  PATCH  /admin/productos/{id}/stock solo stock (lo usa PantallaAdminInventario)
  DELETE /admin/productos/{id}

Respuesta (igual que la versión de tu compañero):
  {"success": bool, "data": ..., "message": "...", "timestamp": "..."}
"""
import json
import os
import re
from datetime import datetime
from decimal import Decimal, InvalidOperation

import boto3
from boto3.dynamodb.conditions import Attr

dynamodb = boto3.resource('dynamodb')
tabla_productos = dynamodb.Table(os.environ.get('TABLA_PRODUCTOS', 'Rosita_Productos'))
STOCK_MINIMO = int(os.environ.get('STOCK_MINIMO', '30'))  # mismo umbral que la app ("Mínimo: 30")

CATEGORIAS = ["Todos", "Herramientas", "Construcción", "Gasfitería", "Pinturas", "Electricidad"]
ETIQUETAS_STOCK = {"Agotado", "Stock Bajo", "Disponible"}
CAMPOS_TEXTO = ['sku', 'nombre', 'marca', 'subtituloMarca', 'categoria', 'detalleExtra', 'etiqueta', 'descripcion']


# ----------------------------------------------------------------- respuesta (formato del compañero)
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
    def __init__(self, status, mensaje):
        super().__init__(mensaje)
        self.status = status
        self.mensaje = mensaje


# ----------------------------------------------------------------- utilidades
def ruta_y_metodo(event):
    """Funciona con HTTP API (routeKey/rawPath) y REST API (path/httpMethod), con o sin stage."""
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


def a_decimal(valor, campo, permitir_nulo=False):
    if valor is None or valor == '':
        if permitir_nulo:
            return None
        raise ErrorApi(400, f"{campo} es obligatorio")
    try:
        d = Decimal(str(valor))
    except (InvalidOperation, ValueError):
        raise ErrorApi(400, f"{campo} debe ser numérico")
    if d < 0:
        raise ErrorApi(400, f"{campo} no puede ser negativo")
    return d.quantize(Decimal('0.01'))


def a_entero(valor, campo):
    try:
        n = int(Decimal(str(valor)))
    except (InvalidOperation, ValueError, TypeError):
        raise ErrorApi(400, f"{campo} debe ser un número entero")
    if n < 0:
        raise ErrorApi(400, f"{campo} no puede ser negativo")
    return n


def a_bool(valor):
    if isinstance(valor, str):
        return valor.strip().lower() == 'true'
    return bool(valor)


def scan_todo(**kwargs):
    resp = tabla_productos.scan(**kwargs)
    items = resp.get('Items', [])
    while 'LastEvaluatedKey' in resp:
        resp = tabla_productos.scan(ExclusiveStartKey=resp['LastEvaluatedKey'], **kwargs)
        items.extend(resp.get('Items', []))
    return items


def orden_id(p):
    i = str(p.get('id', ''))
    return int(i) if i.isdigit() else 10 ** 9


def normalizar(p):
    """Deja cada campo con el tipo que espera ProductoDto.kt (evita que Gson falle con "" o "45")."""
    if not p:
        return p
    out = dict(p)
    out['id'] = str(p.get('id', ''))
    for c in CAMPOS_TEXTO:
        out[c] = '' if p.get(c) is None else str(p.get(c))
    try:
        out['precio'] = Decimal(str(p.get('precio', 0) or 0))
    except InvalidOperation:
        out['precio'] = Decimal('0')
    pa = p.get('precioAnterior')
    try:
        out['precioAnterior'] = Decimal(str(pa)) if pa not in (None, '') else None
    except InvalidOperation:
        out['precioAnterior'] = None
    try:
        out['stock'] = int(Decimal(str(p.get('stock', 0) or 0)))
    except InvalidOperation:
        out['stock'] = 0
    out['esEtiquetaNaranja'] = a_bool(p.get('esEtiquetaNaranja', False))
    if not isinstance(p.get('incluyeCaja'), list):
        out.pop('incluyeCaja', None)  # la app pone su lista por defecto si viene null
    return out


def buscar_producto(identificador):
    """Acepta id ("2") o SKU ("HER-001"). El SKU coincide en la app y en DynamoDB; los id no siempre."""
    identificador = str(identificador).strip()
    item = tabla_productos.get_item(Key={'id': identificador}).get('Item')
    if item:
        return item
    if not identificador.isdigit():
        encontrados = scan_todo(FilterExpression=Attr('sku').eq(identificador.upper()))
        if encontrados:
            return encontrados[0]
    return None


def etiquetas_por_stock(item, stock):
    """Misma lógica que PantallaAdminInventario: 0 -> Agotado, <30 -> Stock Bajo, si no conserva la etiqueta.
    La etiqueta comercial ("Envío Gratis", "Oferta"...) se guarda en etiquetaComercial para poder restaurarla."""
    actual = str(item.get('etiqueta', '') or '')
    comercial = item.get('etiquetaComercial') or (actual if actual not in ETIQUETAS_STOCK else '')
    if stock == 0:
        return {'etiqueta': 'Agotado', 'detalleExtra': 'Agotado', 'etiquetaComercial': comercial}
    if stock < STOCK_MINIMO:
        return {'etiqueta': 'Stock Bajo', 'detalleExtra': f'Stock: {stock} und', 'etiquetaComercial': comercial}
    return {'etiqueta': comercial or 'Disponible', 'detalleExtra': f'Stock: {stock} und', 'etiquetaComercial': comercial}


def siguiente_id():
    ids = [int(p['id']) for p in scan_todo(ProjectionExpression='id') if str(p.get('id', '')).isdigit()]
    return str(max(ids) + 1 if ids else 1)


def validar_categoria(cat):
    if cat not in CATEGORIAS or cat == 'Todos':
        raise ErrorApi(400, "Categoría inválida. Usa: " + ", ".join(CATEGORIAS[1:]))


# ----------------------------------------------------------------- rutas
def listar(event, solo_criticos=False):
    q = event.get('queryStringParameters') or {}
    items = [normalizar(p) for p in scan_todo()]
    if solo_criticos:
        items = [p for p in items if p['stock'] < STOCK_MINIMO]
    if q.get('categoria') and q['categoria'] != 'Todos':
        items = [p for p in items if p['categoria'] == q['categoria']]
    texto = (q.get('q') or '').strip().lower()
    if texto:
        items = [p for p in items if texto in p['nombre'].lower() or texto in p['marca'].lower() or texto in p['sku'].lower()]
    items.sort(key=orden_id)
    return responder(200, True, {"items": items, "nextKey": None})


def detalle(identificador):
    item = buscar_producto(identificador)
    if not item:
        raise ErrorApi(404, "Producto no encontrado")
    return responder(200, True, normalizar(item))


def crear(event):
    b = leer_body(event)
    faltan = [c for c in ['nombre', 'categoria', 'precio'] if b.get(c) in (None, '')]
    if faltan:
        raise ErrorApi(400, "Faltan campos obligatorios: " + ", ".join(faltan))
    validar_categoria(b['categoria'])
    stock = a_entero(b.get('stock', 0), 'stock')

    # La app manda el id local (puede chocar con uno existente). Si ya existe o es 0, se genera el siguiente.
    prod_id = str(b.get('id') or '').strip()
    if not prod_id.isdigit() or prod_id == '0' or tabla_productos.get_item(Key={'id': prod_id}).get('Item'):
        prod_id = siguiente_id()
    sku = str(b.get('sku') or f"SKU-{prod_id}").strip().upper()
    if scan_todo(FilterExpression=Attr('sku').eq(sku)):
        raise ErrorApi(409, f"Ya existe un producto con el SKU {sku}")

    item = {
        'id': prod_id, 'sku': sku, 'nombre': str(b['nombre']).strip(),
        'marca': str(b.get('marca', '')).strip(), 'subtituloMarca': str(b.get('subtituloMarca', '')),
        'categoria': b['categoria'], 'precio': a_decimal(b['precio'], 'precio'),
        'esEtiquetaNaranja': a_bool(b.get('esEtiquetaNaranja', False)), 'stock': stock,
        'descripcion': str(b.get('descripcion', '')),
        'etiqueta': str(b.get('etiqueta') or 'Nuevo'),
        'detalleExtra': str(b.get('detalleExtra') or f"Stock: {stock} und"),
    }
    pa = a_decimal(b.get('precioAnterior'), 'precioAnterior', permitir_nulo=True)
    if pa is not None:
        item['precioAnterior'] = pa
    if isinstance(b.get('incluyeCaja'), list):
        item['incluyeCaja'] = [str(x) for x in b['incluyeCaja']]
    if stock < STOCK_MINIMO:
        item.update(etiquetas_por_stock(item, stock))

    try:
        tabla_productos.put_item(Item=item, ConditionExpression='attribute_not_exists(id)')
    except tabla_productos.meta.client.exceptions.ConditionalCheckFailedException:
        raise ErrorApi(409, "Otro producto se creó con el mismo id, intenta de nuevo")
    return responder(201, True, normalizar(item), "Producto creado")


def actualizar(identificador, event):
    """Actualización PARCIAL: la versión anterior usaba put_item y borraba precioAnterior,
    incluyeCaja, etc. cuando la app no los enviaba (Gson omite los null)."""
    actual = buscar_producto(identificador)
    if not actual:
        raise ErrorApi(404, "Producto no encontrado")
    b = leer_body(event)

    cambios = {}
    for c in ['nombre', 'marca', 'subtituloMarca', 'descripcion', 'detalleExtra', 'etiqueta']:
        if c in b and b[c] is not None:
            cambios[c] = str(b[c])
    if b.get('sku'):
        sku = str(b['sku']).strip().upper()
        if sku != actual.get('sku') and [p for p in scan_todo(FilterExpression=Attr('sku').eq(sku)) if p['id'] != actual['id']]:
            raise ErrorApi(409, f"Ya existe otro producto con el SKU {sku}")
        cambios['sku'] = sku
    if 'categoria' in b and b['categoria'] is not None:
        validar_categoria(b['categoria'])
        cambios['categoria'] = b['categoria']
    if 'precio' in b and b['precio'] is not None:
        cambios['precio'] = a_decimal(b['precio'], 'precio')
    if 'precioAnterior' in b:
        cambios['precioAnterior'] = a_decimal(b['precioAnterior'], 'precioAnterior', permitir_nulo=True)
    if 'esEtiquetaNaranja' in b and b['esEtiquetaNaranja'] is not None:
        cambios['esEtiquetaNaranja'] = a_bool(b['esEtiquetaNaranja'])
    if isinstance(b.get('incluyeCaja'), list):
        cambios['incluyeCaja'] = [str(x) for x in b['incluyeCaja']]
    if 'stock' in b and b['stock'] is not None:
        stock = a_entero(b['stock'], 'stock')
        cambios['stock'] = stock
        if stock < STOCK_MINIMO or actual.get('etiqueta') in ('Agotado', 'Stock Bajo'):
            base = dict(actual, **{k: v for k, v in cambios.items() if k == 'etiqueta'})
            cambios.update(etiquetas_por_stock(base, stock))
    if not cambios:
        raise ErrorApi(400, "No se envió ningún campo para actualizar")

    sets, quitar, nombres, valores = [], [], {}, {}
    for i, (campo, valor) in enumerate(cambios.items()):
        nombres[f'#c{i}'] = campo
        if valor is None:
            quitar.append(f'#c{i}')
        else:
            valores[f':v{i}'] = valor
            sets.append(f'#c{i} = :v{i}')
    expr = ('SET ' + ', '.join(sets) if sets else '') + (' REMOVE ' + ', '.join(quitar) if quitar else '')
    kwargs = dict(Key={'id': actual['id']}, UpdateExpression=expr.strip(), ExpressionAttributeNames=nombres,
                  ConditionExpression='attribute_exists(id)', ReturnValues='ALL_NEW')
    if valores:
        kwargs['ExpressionAttributeValues'] = valores
    res = tabla_productos.update_item(**kwargs)
    return responder(200, True, normalizar(res['Attributes']), "Producto actualizado")


def actualizar_stock(identificador, event):
    actual = buscar_producto(identificador)
    if not actual:
        raise ErrorApi(404, "Producto no encontrado")
    b = leer_body(event)
    if b.get('stock') is None:
        raise ErrorApi(400, "stock es obligatorio")
    stock = a_entero(b['stock'], 'stock')
    et = etiquetas_por_stock(actual, stock)
    res = tabla_productos.update_item(
        Key={'id': actual['id']},
        UpdateExpression="SET stock = :s, etiqueta = :e, detalleExtra = :d, etiquetaComercial = :c",
        ConditionExpression='attribute_exists(id)',
        ExpressionAttributeValues={':s': stock, ':e': et['etiqueta'], ':d': et['detalleExtra'], ':c': et['etiquetaComercial']},
        ReturnValues="ALL_NEW",
    )
    return responder(200, True, normalizar(res['Attributes']), "Stock actualizado")


def eliminar(identificador):
    actual = buscar_producto(identificador)
    if not actual:
        raise ErrorApi(404, "Producto no encontrado")
    tabla_productos.delete_item(Key={'id': actual['id']})
    return responder(200, True, {"deletedId": actual['id']}, "Producto eliminado")


# ----------------------------------------------------------------- router
def lambda_handler(event, context):
    try:
        metodo, ruta = ruta_y_metodo(event)
        if metodo == 'OPTIONS':
            return responder(200, True, None, "CORS OK")

        if metodo == 'GET' and ruta.endswith('/categorias'):
            return responder(200, True, CATEGORIAS)
        if metodo == 'GET' and ruta.endswith('/admin/stock-critico'):
            return listar(event, solo_criticos=True)
        if metodo == 'GET' and (ruta.endswith('/productos')):
            return listar(event)

        m = re.search(r'/admin/productos/([^/]+)/stock$', ruta)
        if m and metodo == 'PATCH':
            return actualizar_stock(m.group(1), event)

        if metodo == 'POST' and ruta.endswith('/admin/productos'):
            return crear(event)

        m = re.search(r'/admin/productos/([^/]+)$', ruta)
        if m and metodo == 'PUT':
            return actualizar(m.group(1), event)
        if m and metodo == 'DELETE':
            return eliminar(m.group(1))

        m = re.search(r'/productos/([^/]+)$', ruta)
        if m and metodo == 'GET':
            return detalle(m.group(1))

        return responder(404, False, None, f"Ruta no encontrada: {metodo} {ruta}")
    except ErrorApi as e:
        return responder(e.status, False, None, e.mensaje)
    except Exception as e:
        print('ERROR', repr(e))
        return responder(500, False, None, "Error interno del servidor")
