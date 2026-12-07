import json
import boto3
from datetime import datetime

dynamodb = boto3.resource('dynamodb')
tabla_usuarios = dynamodb.Table('Rosita_Usuarios')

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
        }, default=str)
    }

def lambda_handler(event, context):
    ruta = event.get('rawPath', '') or event.get('path', '')
    metodo = event.get('requestContext', {}).get('http', {}).get('method', '') or event.get('httpMethod', '')

    if metodo == 'OPTIONS':
        return responder(200, True, None, "CORS OK")

    body = json.loads(event.get('body') or '{}')

    # GET /usuarios (Lista todos los usuarios registrados en DynamoDB)
    if ruta.endswith('/usuarios') and metodo == 'GET':
        items = tabla_usuarios.scan().get('Items', [])
        for u in items:
            u.pop('password', None)
        return responder(200, True, {"items": items, "total": len(items)})

    # POST /auth/registro
    if ruta.endswith('/auth/registro') and metodo == 'POST':
        documento = str(body.get('documento') or body.get('correo') or '').strip()
        if not documento:
            return responder(400, False, None, "Documento o correo obligatorio")

        item = {
            'documento': documento,
            'nombre': body.get('nombre', ''),
            'correo': body.get('correo', documento),
            'password': body.get('password', ''),
            'telefono': body.get('telefono', ''),
            'tipo': body.get('tipo', 'PERSONA'),
            'rol': 'ADMIN' if documento == 'admin' else 'CLIENTE'
        }
        tabla_usuarios.put_item(Item=item)
        return responder(200, True, {
            "token": f"jwt-rosita-{documento}",
            "nombre": item['nombre'],
            "correo": item['correo'],
            "rol": item['rol']
        }, "Usuario registrado correctamente")

    # POST /auth/login
    if ruta.endswith('/auth/login') and metodo == 'POST':
        credencial = str(body.get('correo') or body.get('documento') or '').strip()
        password = str(body.get('password', ''))

        res = tabla_usuarios.get_item(Key={'documento': credencial})
        usuario = res.get('Item')

        if usuario and str(usuario.get('password')) == password:
            return responder(200, True, {
                "token": f"jwt-rosita-{credencial}",
                "nombre": usuario.get('nombre'),
                "correo": usuario.get('correo'),
                "rol": usuario.get('rol', 'CLIENTE')
            }, "Inicio de sesión exitoso")

        return responder(401, False, None, "Credenciales incorrectas")

    # GET /auth/perfil
    if ruta.endswith('/auth/perfil') and metodo == 'GET':
        headers = event.get('headers') or {}
        auth_header = headers.get('authorization') or headers.get('Authorization') or ''
        documento = auth_header.replace('Bearer jwt-rosita-', '').strip()
        if documento:
            res = tabla_usuarios.get_item(Key={'documento': documento})
            usuario = res.get('Item')
            if usuario:
                return responder(200, True, {
                    "token": f"jwt-rosita-{documento}",
                    "nombre": usuario.get('nombre'),
                    "correo": usuario.get('correo'),
                    "rol": usuario.get('rol', 'CLIENTE')
                })
        return responder(401, False, None, "Token inválido o no enviado")

    return responder(404, False, None, f"Ruta no encontrada: {metodo} {ruta}")