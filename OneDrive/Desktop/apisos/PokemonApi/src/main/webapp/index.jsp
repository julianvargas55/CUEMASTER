<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Pokemon API - Registro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <link href="https://cdn.datatables.net/1.13.6/css/dataTables.bootstrap5.min.css" rel="stylesheet"/>
    <link href="css/styles.css" rel="stylesheet"/>
</head>
<body class="bg-light">
<div class="container py-4">
    <h1 class="mb-3">Pokédex Personal</h1>

    <div class="card mb-4">
        <div class="card-header">Buscar en PokéAPI</div>
        <div class="card-body">
            <div class="row g-2 align-items-end">
                <div class="col-sm-6">
                    <label class="form-label">Nombre o ID del Pokémon</label>
                    <input type="text" id="txtBuscar" class="form-control" placeholder="pikachu o 25"/>
                </div>
                <div class="col-sm-3">
                    <button class="btn btn-primary w-100" id="btnConsultar">Consultar</button>
                </div>
                <div class="col-sm-3 text-center">
                    <img id="imgSprite" src="" alt="sprite" class="img-fluid" style="max-height:80px; display:none;"/>
                </div>
            </div>
        </div>
    </div>

    <div class="card mb-4">
        <div class="card-header">Registro de Pokémon</div>
        <div class="card-body">
            <form id="frmPokemon" novalidate>
                <div class="row g-3">
                    <input type="hidden" id="id"/>
                    <div class="col-md-3">
                        <label class="form-label">Código Registro *</label>
                        <input type="text" class="form-control" id="codigoRegistro" required placeholder="Ej: POKE001"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Pokemon ID *</label>
                        <input type="number" class="form-control" id="pokemonId" required min="1" placeholder="Ej: 25"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Nombre *</label>
                        <input type="text" class="form-control" id="nombre" required placeholder="Ej: Pikachu"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Nombre Japonés</label>
                        <input type="text" class="form-control" id="nombreJapones"/>
                    </div>

                    <div class="col-md-3">
                        <label class="form-label">Tipo 1</label>
                        <input type="text" class="form-control" id="tipo1"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Tipo 2</label>
                        <input type="text" class="form-control" id="tipo2"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Altura (m)</label>
                        <input type="number" step="0.01" class="form-control" id="altura"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Peso (kg)</label>
                        <input type="number" step="0.01" class="form-control" id="peso"/>
                    </div>

                    <div class="col-md-4">
                        <label class="form-label">Habilidad 1</label>
                        <input type="text" class="form-control" id="habilidad1"/>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Habilidad 2</label>
                        <input type="text" class="form-control" id="habilidad2"/>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Habilidad Oculta</label>
                        <input type="text" class="form-control" id="habilidadOculta"/>
                    </div>

                    <div class="col-md-2"><label class="form-label">HP</label><input type="number" class="form-control" id="hp"/></div>
                    <div class="col-md-2"><label class="form-label">Ataque</label><input type="number" class="form-control" id="ataque"/></div>
                    <div class="col-md-2"><label class="form-label">Defensa</label><input type="number" class="form-control" id="defensa"/></div>
                    <div class="col-md-2"><label class="form-label">Atq. Esp.</label><input type="number" class="form-control" id="ataqueEspecial"/></div>
                    <div class="col-md-2"><label class="form-label">Def. Esp.</label><input type="number" class="form-control" id="defensaEspecial"/></div>
                    <div class="col-md-2"><label class="form-label">Velocidad</label><input type="number" class="form-control" id="velocidad"/></div>

                    <div class="col-md-4">
                        <label class="form-label">Sprite URL</label>
                        <input type="text" class="form-control" id="spriteUrl"/>
                    </div>

                    <div class="col-md-4">
                        <label class="form-label">Nombre Entrenador *</label>
                        <input type="text" class="form-control" id="nombreEntrenador" required placeholder="Tu nombre"/>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Email Entrenador *</label>
                        <input type="email" class="form-control" id="emailEntrenador" required placeholder="tu@email.com">
                    </div>

                    <div class="col-md-4">
                        <label class="form-label">Apodo</label>
                        <input type="text" class="form-control" id="apodo"/>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Nivel</label>
                        <input type="number" class="form-control" id="nivel" min="1" max="100"/>
                    </div>
                    <div class="col-md-3 form-check mt-4">
                        <input type="checkbox" class="form-check-input" id="esCapturado"/>
                        <label class="form-check-label" for="esCapturado">Capturado</label>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Fecha de Captura</label>
                        <input type="date" class="form-control" id="fechaCaptura"/>
                    </div>

                    <div class="col-12">
                        <label class="form-label">Observaciones</label>
                        <textarea class="form-control" id="observaciones" rows="2"></textarea>
                    </div>

                    <div class="col-12 d-flex gap-2">
                        <button class="btn btn-success" id="btnGuardar" type="submit">Guardar</button>
                        <button class="btn btn-warning" id="btnActualizar" type="button" style="display:none;">Actualizar</button>
                        <button class="btn btn-secondary" id="btnCancelar" type="button" style="display:none;">Cancelar</button>
                    </div>
                </div>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">Registros</div>
        <div class="card-body">
            <table id="tblRegistros" class="table table-striped" style="width:100%">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Código</th>
                    <th>Nombre</th>
                    <th>Apodo</th>
                    <th>Entrenador</th>
                    <th>Capturado</th>
                    <th>Acciones</th>
                </tr>
                </thead>
                <tbody></tbody>
            </table>
        </div>
    </div>
</div>

<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/jquery.dataTables.min.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/dataTables.bootstrap5.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<script src="js/app.js"></script>
</body>
</html>
