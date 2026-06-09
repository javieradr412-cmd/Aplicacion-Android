from flask import Flask, request, jsonify
from pymongo import MongoClient

app = Flask(__name__)

# Conexión local a MongoDB Compass
client = MongoClient("mongodb://localhost:27017/")
db = client["app"]

# ----------------------------------------------------
# 1. LOGIN GENERAL (Busca en toda la base de datos)
# ----------------------------------------------------
@app.route('/alumnos/login/<numero_control>', methods=['GET'])
def login_alumno(numero_control):
    try:
        alumno = db.Alumnos.find_one({"numero_control": numero_control})
        if alumno:
            alumno["_id"] = int(alumno["_id"])  # Casteo para Android
            return jsonify(alumno), 200
        return jsonify({"error": "Usuario no encontrado"}), 404
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 2. OBTENER ALUMNOS POR SEMESTRE
# ----------------------------------------------------
@app.route('/alumnos/semestre/<int:semestre>', methods=['GET'])
def get_alumnos_semestre(semestre):
    try:
        alumnos_cursor = db.Alumnos.find({"semestre": semestre})
        lista = []
        for alumno in alumnos_cursor:
            alumno["_id"] = int(alumno["_id"])
            lista.append(alumno)
        return jsonify(lista), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 3. BUSCAR ALUMNO POR NÚMERO DE CONTROL (ADMIN)
# ----------------------------------------------------
@app.route('/alumnos/control/<numero_control>', methods=['GET'])
def buscar_alumno(numero_control):
    try:
        alumno = db.Alumnos.find_one({"numero_control": numero_control})
        if alumno:
            alumno["_id"] = int(alumno["_id"])
            return jsonify(alumno), 200
        return jsonify({"error": "Alumno no encontrado"}), 404
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 4. ELIMINAR ALUMNO (ADMIN)
# ----------------------------------------------------
@app.route('/alumnos/<int:id_alumno>', methods=['DELETE'])
def eliminar_alumno(id_alumno):
    try:
        resultado = db.Alumnos.delete_one({"_id": id_alumno})
        if resultado.deleted_count > 0:
            return jsonify({"mensaje": "Alumno eliminado"}), 200
        return jsonify({"error": "No encontrado"}), 404
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 5. ACTUALIZAR ALUMNO (ADMIN)
# ----------------------------------------------------
@app.route('/alumnos/<int:id_alumno>', methods=['PUT'])
def actualizar_alumno(id_alumno):
    try:
        data = request.json
        resultado = db.Alumnos.update_one(
            {"_id": id_alumno},
            {"$set": data}
        )
        if resultado.matched_count > 0:
            return jsonify({"mensaje": "Alumno actualizado"}), 200
        return jsonify({"error": "No encontrado"}), 404
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 6. MATERIAS POR SEMESTRE
# ----------------------------------------------------
@app.route('/materias/<int:semestre>', methods=['GET'])
def get_materias_semestre(semestre):
    try:
        materias_cursor = db.Materias.find({"semestre": semestre})
        lista = []
        for materia in materias_cursor:
            materia_id = materia.get("materia_id") or str(materia["_id"])
            lista.append({
                "materia_id": int(materia_id),
                "nombre": materia["nombre"],
                "maestro": materia.get("maestro", "Docente"),
                "semestre": materia["semestre"]
            })
        return jsonify(lista), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 7. OBTENER CALIFICACIONES DE UNA MATERIA
# ----------------------------------------------------
@app.route('/calificaciones/<int:id_alumno>/<int:id_materia>', methods=['GET'])
def get_calificacion_materia(id_alumno, id_materia):
    try:
        calificaciones_cursor = db.Calificaciones.find({
            "id_alumno": id_alumno,
            "id_materia": id_materia
        })
        lista = []
        for cal in calificaciones_cursor:
            lista.append({
                "id_alumno": int(cal["id_alumno"]),
                "id_materia": int(cal["id_materia"]),
                "parcial1": float(cal.get("parcial1", 0)),
                "parcial2": float(cal.get("parcial2", 0)),
                "parcial3": float(cal.get("parcial3", 0))
            })
        return jsonify(lista), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 8. GUARDAR / ACTUALIZAR CALIFICACIONES 
# ----------------------------------------------------
@app.route('/calificaciones/<int:id_alumno>/<int:id_materia>', methods=['PUT'])
def guardar_calificacion_materia(id_alumno, id_materia):
    try:
        data = request.json
        print(f"\n--- Guardando Alumno {id_alumno}, Materia {id_materia} ---")
        print("Datos recibidos:", data)
        
        filtro = {
            "id_alumno": int(id_alumno),
            "id_materia": int(id_materia)
        }
        
        valores = {
            "$set": {
                "id_alumno": int(id_alumno),
                "id_materia": int(id_materia),
                "parcial1": float(data.get("parcial1", 0.0)),
                "parcial2": float(data.get("parcial2", 0.0)),
                "parcial3": float(data.get("parcial3", 0.0))
            }
        }
        
        resultado = db.Calificaciones.update_one(filtro, valores, upsert=True)
        return jsonify({"mensaje": "Guardado correcto en base de datos"}), 200

    except Exception as e:
        print("Error al guardar en Flask:", str(e))
        return jsonify({"error": str(e)}), 500

# ----------------------------------------------------
# 🆕 9. REGISTRAR NUEVO ALUMNO (POST)
# ----------------------------------------------------
@app.route('/alumnos', methods=['POST'])
def registrar_nuevo_alumno():
    try:
        data = request.json
        print("\n--- Intento de Registro de Alumno ---")
        print("Datos recibidos:", data)

        # Se extrae y valida el ID numérico primario (_id)
        id_alumno = int(data.get("id") or data.get("_id"))

        # Validamos que no existan duplicados de ID o de Número de Control
        if db.Alumnos.find_one({"_id": id_alumno}):
            return jsonify({"error": "El ID del alumno ya existe"}), 400
        if db.Alumnos.find_one({"numero_control": data.get("numero_control")}):
            return jsonify({"error": "El número de control ya está registrado"}), 400

        # Mapeo exacto de la estructura de MongoDB Compass
        documento_alumno = {
            "_id": id_alumno,
            "contrasena": str(data.get("contrasena")),
            "nombre": str(data.get("nombre")),
            "apellido_paterno": str(data.get("apellido_paterno")),
            "apellido_materno": str(data.get("apellido_materno")),
            "semestre": int(data.get("semestre", 1)),
            "numero_control": str(data.get("numero_control")),
            "materias": data.get("materias", []),
            "tipo_usuario": str(data.get("tipo_usuario", "Alumnos/Administrador")),
            "especialidad": str(data.get("especialidad"))
        }

        db.Alumnos.insert_one(documento_alumno)
        print(f"¡Alumno {id_alumno} creado!")
        return jsonify({"mensaje": "Alumno registrado exitosamente"}), 201

    except Exception as e:
        print("Error al registrar en Flask:", str(e))
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)