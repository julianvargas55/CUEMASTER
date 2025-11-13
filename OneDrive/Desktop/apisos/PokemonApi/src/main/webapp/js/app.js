(function(){
  let table;
  const api = {
    base: 'pokemon',
    list: () => fetch(`${api.base}?action=getAll`).then(r=>r.json()),
    getExternal: (p) => fetch(`${api.base}?action=getExternal&param=${encodeURIComponent(p)}`).then(r=>r.json()),
    create: (obj) => fetch(`${api.base}?action=create`, {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(obj)}).then(r=>r.json()),
    update: (obj) => fetch(`${api.base}?action=update`, {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(obj)}).then(r=>r.json()),
    remove: (id) => fetch(`${api.base}?id=${id}`, {method:'DELETE'}).then(r=>r.json())
  };

  function initTable(){
    table = $('#tblRegistros').DataTable({
      data: [],
      columns: [
        {data:'id'},
        {data:'codigoRegistro'},
        {data:'nombre'},
        {data:'apodo'},
        {data:'nombreEntrenador'},
        {data:'esCapturado', render:v=> v? 'Sí':'No'},
        {data:null, render:(_,__,row)=>`
          <button class="btn btn-sm btn-primary btn-edit" data-id="${row.id}">Editar</button>
          <button class="btn btn-sm btn-danger btn-del" data-id="${row.id}">Eliminar</button>
        `}
      ]
    });
  }

  function loadData(){
    api.list().then(data=>{
      table.clear().rows.add(data).draw();
    });
  }

  function fillForm(d){
    const set = (id,v)=> document.getElementById(id).value = v==null? '': v;
    set('pokemonId', d.pokemonId);
    set('nombre', d.nombre);
    set('nombreJapones', d.nombreJapones);
    set('tipo1', d.tipo1);
    set('tipo2', d.tipo2);
    set('altura', d.altura);
    set('peso', d.peso);
    set('habilidad1', d.habilidad1);
    set('habilidad2', d.habilidad2);
    set('habilidadOculta', d.habilidadOculta);
    set('hp', d.hp);
    set('ataque', d.ataque);
    set('defensa', d.defensa);
    set('ataqueEspecial', d.ataqueEspecial);
    set('defensaEspecial', d.defensaEspecial);
    set('velocidad', d.velocidad);
    set('spriteUrl', d.spriteUrl);
    const img = document.getElementById('imgSprite');
    if (d.spriteUrl){ img.src = d.spriteUrl; img.style.display='inline-block'; } else { img.style.display='none'; }
  }

  function readForm(){
    const get = id => {
      const el = document.getElementById(id);
      return el ? el.value.trim() : '';
    };
    const chk = id => {
      const el = document.getElementById(id);
      return el ? el.checked : false;
    };
    const toInt = v => v && !isNaN(parseInt(v, 10)) ? parseInt(v, 10) : 0;
    const toFloat = v => v && !isNaN(parseFloat(v)) ? parseFloat(v) : 0.0;
    
    // Get form values with defaults
    const formData = {
      id: toInt(get('id')),
      codigoRegistro: get('codigoRegistro') || null,
      pokemonId: toInt(get('pokemonId')),
      nombre: get('nombre') || '',
      nombreJapones: get('nombreJapones') || '',
      tipo1: get('tipo1') || null,
      tipo2: get('tipo2') || null,
      altura: toFloat(get('altura')),
      peso: toFloat(get('peso')),
      habilidad1: get('habilidad1') || null,
      habilidad2: get('habilidad2') || null,
      habilidadOculta: get('habilidadOculta') || null,
      hp: toInt(get('hp')),
      ataque: toInt(get('ataque')),
      defensa: toInt(get('defensa')),
      ataqueEspecial: toInt(get('ataqueEspecial')),
      defensaEspecial: toInt(get('defensaEspecial')),
      velocidad: toInt(get('velocidad')),
      spriteUrl: get('spriteUrl') || null,
      nombreEntrenador: get('nombreEntrenador') || '',
      emailEntrenador: get('emailEntrenador') || '',
      apodo: get('apodo') || null,
      nivel: toInt(get('nivel')),
      esCapturado: chk('esCapturado'),
      fechaCaptura: get('fechaCaptura') || null,
      observaciones: get('observaciones') || null,
      fechaRegistro: new Date().toISOString()
    };
    
    console.log('Form data:', formData); // For debugging
    return formData;
  }

  function validate(obj){
    const errors = [];
    
    // Required fields validation
    const requiredFields = [
      { field: 'codigoRegistro', label: 'Código Registro' },
      { field: 'pokemonId', label: 'Pokemon ID' },
      { field: 'nombre', label: 'Nombre' },
      { field: 'nombreEntrenador', label: 'Nombre Entrenador' },
      { field: 'emailEntrenador', label: 'Email Entrenador' }
    ];
    
    requiredFields.forEach(item => {
      if (!obj[item.field]) {
        errors.push(`${item.label} es requerido`);
      }
    });
    
    // Email format validation
    if (obj.emailEntrenador && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(obj.emailEntrenador)) {
      errors.push('Ingrese un email válido');
    }
    
    // Pokemon ID must be a positive number
    if (obj.pokemonId && (isNaN(obj.pokemonId) || obj.pokemonId <= 0)) {
      errors.push('El ID de Pokémon debe ser un número positivo');
    }
    if (errors.length){
      Swal.fire('Validación', errors.join('\n'), 'warning');
      return false;
    }
    return true;
  }

  function resetForm(){
    document.getElementById('frmPokemon').reset();
    document.getElementById('id').value='';
    document.getElementById('imgSprite').style.display='none';
    document.getElementById('btnGuardar').style.display='inline-block';
    document.getElementById('btnActualizar').style.display='none';
    document.getElementById('btnCancelar').style.display='none';
  }

  function toEdit(row){
    const set = (id,v)=> document.getElementById(id).value = v==null? '': v;
    document.getElementById('id').value = row.id;
    set('codigoRegistro', row.codigoRegistro);
    set('pokemonId', row.pokemonId);
    set('nombre', row.nombre);
    set('nombreJapones', row.nombreJapones);
    set('tipo1', row.tipo1);
    set('tipo2', row.tipo2);
    set('altura', row.altura);
    set('peso', row.peso);
    set('habilidad1', row.habilidad1);
    set('habilidad2', row.habilidad2);
    set('habilidadOculta', row.habilidadOculta);
    set('hp', row.hp);
    set('ataque', row.ataque);
    set('defensa', row.defensa);
    set('ataqueEspecial', row.ataqueEspecial);
    set('defensaEspecial', row.defensaEspecial);
    set('velocidad', row.velocidad);
    set('spriteUrl', row.spriteUrl);
    set('nombreEntrenador', row.nombreEntrenador);
    set('emailEntrenador', row.emailEntrenador);
    set('apodo', row.apodo);
    set('nivel', row.nivel);
    document.getElementById('esCapturado').checked = !!row.esCapturado;
    set('fechaCaptura', row.fechaCaptura);
    set('observaciones', row.observaciones);
    const img = document.getElementById('imgSprite');
    if (row.spriteUrl){ img.src = row.spriteUrl; img.style.display='inline-block'; } else { img.style.display='none'; }
    document.getElementById('btnGuardar').style.display='none';
    document.getElementById('btnActualizar').style.display='inline-block';
    document.getElementById('btnCancelar').style.display='inline-block';
  }

  function showError(message) {
    Swal.fire({
      icon: 'error',
      title: 'Error',
      html: message,
      confirmButtonText: 'Entendido'
    });
  }

  function bindEvents(){
    // Search button click handler
    document.getElementById('btnConsultar').addEventListener('click', function(){
      const p = document.getElementById('txtBuscar').value.trim();
      if (!p) {
        showError('Por favor ingrese un nombre o ID de Pokémon para buscar');
        return;
      }
      
      const $btn = $(this);
      const originalText = $btn.html();
      $btn.prop('disabled', true).html('<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Buscando...');
      
      api.getExternal(p)
        .then(r => {
          if (!r.success) {
            showError(r.message || 'No se encontró el Pokémon');
            return;
          }
          fillForm(r.data);
        })
        .catch(error => {
          console.error('Error:', error);
          showError('Error al conectar con la API de Pokémon');
        })
        .finally(() => {
          $btn.prop('disabled', false).html(originalText);
        });
    });

    // Form submission handler
    document.getElementById('frmPokemon').addEventListener('submit', function(e) {
      e.preventDefault();
      
      const submitBtn = this.querySelector('button[type="submit"]');
      const originalBtnText = submitBtn.innerHTML;
      
      // Show loading state
      submitBtn.disabled = true;
      submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Procesando...';
      
      // Read and validate form data
      const formData = readForm();
      
      // Validate required fields
      const requiredFields = [
        { field: 'codigoRegistro', label: 'Código de Registro' },
        { field: 'pokemonId', label: 'ID de Pokémon' },
        { field: 'nombre', label: 'Nombre' },
        { field: 'nombreEntrenador', label: 'Nombre del Entrenador' },
        { field: 'emailEntrenador', label: 'Email del Entrenador' }
      ];
      
      const missingFields = [];
      requiredFields.forEach(field => {
        if (!formData[field.field]) {
          missingFields.push(field.label);
        }
      });
      
      if (missingFields.length > 0) {
        showError('Los siguientes campos son obligatorios: ' + missingFields.join(', '));
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalBtnText;
        return;
      }
      
      // Validate email format
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (formData.emailEntrenador && !emailRegex.test(formData.emailEntrenador)) {
        showError('Por favor ingrese un email válido');
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalBtnText;
        return;
      }
      
      console.log('Enviando datos al servidor:', formData);
      
      // Determine if this is a create or update operation
      const action = formData.id ? 'update' : 'create';
      
      // Send the request to the server
      fetch(`pokemon?action=${action}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(formData)
      })
      .then(response => response.json())
      .then(data => {
        console.log('Respuesta del servidor:', data);
        
        if (data.success) {
          // Show success message
          const message = action === 'create' 
            ? '¡Registro creado exitosamente!' 
            : 'Registro actualizado correctamente';
          
          Swal.fire({
            icon: 'success',
            title: '¡Éxito!',
            text: message,
            timer: 3000,
            showConfirmButton: false
          });
          
          // Reset form and reload data
          resetForm();
          loadData();
        } else {
          // Show error from server
          showError(data.message || 'Error al procesar la solicitud en el servidor');
        }
      })
      .catch(error => {
        console.error('Error en la solicitud:', error);
        showError('Error de conexión con el servidor. Por favor, intente de nuevo.');
      })
      .finally(() => {
        // Restore button state
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalBtnText;
      });
    });

    document.getElementById('btnActualizar').addEventListener('click', function(){
      const obj = readForm();
      if (!obj.id) return Swal.fire('Error','Sin ID para actualizar','error');
      const errors = validate(obj);
      if (errors.length) {
        showError(errors.join('<br>'));
        return;
      }
      api.update(obj).then(r=>{
        if (r.success){
          Swal.fire('Éxito','Registro actualizado','success');
          resetForm();
          loadData();
        } else Swal.fire('Error','No se pudo actualizar','error');
      }).catch(()=> Swal.fire('Error','Fallo en servidor','error'));
    });

    document.getElementById('btnCancelar').addEventListener('click', resetForm);

    $('#tblRegistros').on('click','.btn-edit', function(){
      const id = $(this).data('id');
      const row = table.row($(this).parents('tr')).data();
      toEdit(row);
      window.scrollTo({top:0, behavior:'smooth'});
    });

    $('#tblRegistros').on('click','.btn-del', function(){
      const id = $(this).data('id');
      Swal.fire({title:'¿Eliminar?', text:'Esta acción no se puede deshacer', icon:'warning', showCancelButton:true}).then(res=>{
        if (res.isConfirmed){
          api.remove(id).then(r=>{
            if (r.success){ Swal.fire('Eliminado','Registro eliminado','success'); loadData(); }
            else Swal.fire('Error','No se pudo eliminar','error');
          }).catch(()=> Swal.fire('Error','Fallo en servidor','error'));
        }
      });
    });
  }

  $(document).ready(function(){
    initTable();
    bindEvents();
    loadData();
  });
})();
