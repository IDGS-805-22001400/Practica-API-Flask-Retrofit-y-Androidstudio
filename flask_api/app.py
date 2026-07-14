"""
API REST en Flask para la Agenda de Contactos.
Implementa las operaciones CRUD que consume la app Android (Kotlin + Retrofit).

Endpoints:
    GET    /contactos           -> Lista todos los contactos
    GET    /contactos/<id>      -> Obtiene un contacto por id
    POST   /contactos           -> Crea un nuevo contacto
    PUT    /contactos/<id>      -> Actualiza un contacto existente
    DELETE /contactos/<id>      -> Elimina un contacto

Para ejecutar:
    pip install -r requirements.txt
    python app.py

Por defecto corre en http://0.0.0.0:5000/
En el emulador de Android Studio, la app debe apuntar a http://10.0.2.2:5000/
"""

import sqlite3
from flask import Flask, request, jsonify, g

app = Flask(__name__)
DATABASE = "contactos.db"


def obtener_db():
    db = getattr(g, "_database", None)
    if db is None:
        db = g._database = sqlite3.connect(DATABASE)
        db.row_factory = sqlite3.Row
    return db


@app.teardown_appcontext
def cerrar_conexion(exception):
    db = getattr(g, "_database", None)
    if db is not None:
        db.close()


def inicializar_db():
    with app.app_context():
        db = obtener_db()
        db.execute(
            """
            CREATE TABLE IF NOT EXISTS contactos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                telefono TEXT NOT NULL,
                email TEXT NOT NULL,
                direccion TEXT
            )
            """
        )
        db.commit()


def contacto_a_dict(fila):
    return {
        "id": fila["id"],
        "nombre": fila["nombre"],
        "telefono": fila["telefono"],
        "email": fila["email"],
        "direccion": fila["direccion"],
    }


@app.route("/contactos", methods=["GET"])
def listar_contactos():
    db = obtener_db()
    filas = db.execute("SELECT * FROM contactos ORDER BY id DESC").fetchall()
    return jsonify([contacto_a_dict(f) for f in filas]), 200


@app.route("/contactos/<int:contacto_id>", methods=["GET"])
def obtener_contacto(contacto_id):
    db = obtener_db()
    fila = db.execute(
        "SELECT * FROM contactos WHERE id = ?", (contacto_id,)
    ).fetchone()
    if fila is None:
        return jsonify({"error": "Contacto no encontrado"}), 404
    return jsonify(contacto_a_dict(fila)), 200


@app.route("/contactos", methods=["POST"])
def crear_contacto():
    datos = request.get_json(silent=True)
    if not datos:
        return jsonify({"error": "JSON inválido o vacío"}), 400

    nombre = datos.get("nombre")
    telefono = datos.get("telefono")
    email = datos.get("email")
    direccion = datos.get("direccion", "")

    if not nombre or not telefono or not email:
        return jsonify({"error": "nombre, telefono y email son obligatorios"}), 400

    db = obtener_db()
    cursor = db.execute(
        "INSERT INTO contactos (nombre, telefono, email, direccion) VALUES (?, ?, ?, ?)",
        (nombre, telefono, email, direccion),
    )
    db.commit()

    nuevo = db.execute(
        "SELECT * FROM contactos WHERE id = ?", (cursor.lastrowid,)
    ).fetchone()
    return jsonify(contacto_a_dict(nuevo)), 201


@app.route("/contactos/<int:contacto_id>", methods=["PUT"])
def actualizar_contacto(contacto_id):
    db = obtener_db()
    existente = db.execute(
        "SELECT * FROM contactos WHERE id = ?", (contacto_id,)
    ).fetchone()
    if existente is None:
        return jsonify({"error": "Contacto no encontrado"}), 404

    datos = request.get_json(silent=True)
    if not datos:
        return jsonify({"error": "JSON inválido o vacío"}), 400

    nombre = datos.get("nombre", existente["nombre"])
    telefono = datos.get("telefono", existente["telefono"])
    email = datos.get("email", existente["email"])
    direccion = datos.get("direccion", existente["direccion"])

    db.execute(
        "UPDATE contactos SET nombre=?, telefono=?, email=?, direccion=? WHERE id=?",
        (nombre, telefono, email, direccion, contacto_id),
    )
    db.commit()

    actualizado = db.execute(
        "SELECT * FROM contactos WHERE id = ?", (contacto_id,)
    ).fetchone()
    return jsonify(contacto_a_dict(actualizado)), 200


@app.route("/contactos/<int:contacto_id>", methods=["DELETE"])
def eliminar_contacto(contacto_id):
    db = obtener_db()
    existente = db.execute(
        "SELECT * FROM contactos WHERE id = ?", (contacto_id,)
    ).fetchone()
    if existente is None:
        return jsonify({"error": "Contacto no encontrado"}), 404

    db.execute("DELETE FROM contactos WHERE id = ?", (contacto_id,))
    db.commit()
    return "", 204


@app.errorhandler(500)
def error_interno(e):
    return jsonify({"error": "Error interno del servidor"}), 500


if __name__ == "__main__":
    inicializar_db()
    app.run(host="0.0.0.0", port=5000, debug=True)
