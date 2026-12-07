import json
import boto3
from boto3.dynamodb.conditions import Attr
from decimal import Decimal
from datetime import datetime

dynamodb = boto3.resource('dynamodb')
tabla_pedidos = dynamodb.Table('Rosita_Pedidos')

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
        }, default=decimal_default)
    }

def lambda_handler(event, context):
    ruta = event.get('rawPath', '') or event.get('path', '')
    metodo = event.get('requestContext', {}).get('http', {}).get('method', '') or event.get('httpMethod', '')

    if metodo == 'OPTIONS':
        return responder(200, True, None, "CORS OK")

    params = event.get('pathParameters') or {}
    query = event.get('queryStringParameters') or {}
    body = json.loads(event.get('body') or '{}')

    # GET /admin/choferes
    if ruta.endswith('/admin/choferes') and metodo == 'GET':
        choferes = [
            {"nombre": "Carlos Mendoza", "placa": "ABC-452 (Camión 3T)", "telefono": "991234567"},
            {"nombre": "Luis Alberto Rojas", "placa": "XYZ-890 (Furgoneta)", "telefono": "992345678"},
            {"nombre": "Jorge Luis Quispe", "placa": "B4K-112 (Camioneta)", "telefono": "993456789"}
        ]
        return responder(200, True, choferes)

    # POST /pedidos
    if ruta.endswith('/pedidos') and metodo == 'POST':
        codigo = str(body.get('codigo') or f"ROS-{int(datetime.utcnow().timestamp())}")
        item = {
            'codigo': codigo,
            'usuario': str(body.get('usuario', '')).strip(),
            'cantidadProductos': int(body.get('cantidadProductos', 0)),
            'resumenProductos': body.get('resumenProductos', ''),
            'montoTotal': Decimal(str(body.get('montoTotal', 0.0))),
            'metodoPago': body.get('metodoPago', ''),
            'comprobante': body.get('comprobante', ''),
            'destino': body.get('destino', ''),
            'receptor': body.get('receptor', ''),
            'estado': body.get('estado', 'Pendiente de Despacho'),
            'chofer': body.get('chofer', 'Sin asignar'),
            'placa': body.get('placa', ''),
            'confirmadoPorChofer': False
        }
        tabla_pedidos.put_item(Item=item)
        return responder(201, True, item, "Pedido registrado exitosamente")

    # GET /admin/pedidos (Devuelve TODOS los pedidos para el panel Admin)
    if '/admin/pedidos' in ruta and metodo == 'GET':
        items = tabla_pedidos.scan().get('Items', [])
        return responder(200, True, {"items": items, "nextKey": None})

    # GET /pedidos (Filtra solo los pedidos del usuario logueado)
    if ruta.endswith('/pedidos') and metodo == 'GET':
        usuario_filtro = str(query.get('usuario', '')).strip()
        if usuario_filtro:
            res = tabla_pedidos.scan(FilterExpression=Attr('usuario').eq(usuario_filtro))
            items = res.get('Items', [])
        else:
            items = tabla_pedidos.scan().get('Items', [])
        return responder(200, True, {"items": items, "nextKey": None})

    # GET /pedidos/{codigo}
    if '/pedidos/' in ruta and '/admin/' not in ruta and metodo == 'GET':
        codigo = str(params.get('codigo') or ruta.split('/')[-1]).strip()
        res = tabla_pedidos.get_item(Key={'codigo': codigo})
        item = res.get('Item')
        if item:
            return responder(200, True, item)
        return responder(404, False, None, "Pedido no encontrado")

    # PATCH /admin/pedidos/{codigo}/chofer
    if ruta.endswith('/chofer') and metodo == 'PATCH':
        codigo = str(params.get('codigo') or ruta.split('/')[-2]).strip()
        res = tabla_pedidos.update_item(
            Key={'codigo': codigo},
            UpdateExpression="SET chofer = :c, placa = :p, estado = :e, confirmadoPorChofer = :f",
            ExpressionAttributeValues={
                ':c': body.get('chofer', ''),
                ':p': body.get('placa', ''),
                ':e': 'En Camino',
                ':f': False
            },
            ReturnValues="ALL_NEW"
        )
        return responder(200, True, res.get('Attributes', {"codigo": codigo}), "Chofer asignado")

    # PATCH /admin/pedidos/{codigo}/entrega-chofer
    if ruta.endswith('/entrega-chofer') and metodo == 'PATCH':
        codigo = str(params.get('codigo') or ruta.split('/')[-2]).strip()
        res = tabla_pedidos.update_item(
            Key={'codigo': codigo},
            UpdateExpression="SET estado = :e, confirmadoPorChofer = :f",
            ExpressionAttributeValues={':e': 'Entregado por Chofer', ':f': True},
            ReturnValues="ALL_NEW"
        )
        return responder(200, True, res.get('Attributes', {"codigo": codigo}), "Entrega confirmada por chofer")

    # PATCH /admin/pedidos/{codigo}/recepcion
    if ruta.endswith('/recepcion') and metodo == 'PATCH':
        codigo = str(params.get('codigo') or ruta.split('/')[-2]).strip()
        res = tabla_pedidos.update_item(
            Key={'codigo': codigo},
            UpdateExpression="SET estado = :e",
            ExpressionAttributeValues={':e': 'Pedido Recibido'},
            ReturnValues="ALL_NEW"
        )
        return responder(200, True, res.get('Attributes', {"codigo": codigo}), "Recepción confirmada")

    return responder(404, False, None, f"Ruta no encontrada: {metodo} {ruta}")