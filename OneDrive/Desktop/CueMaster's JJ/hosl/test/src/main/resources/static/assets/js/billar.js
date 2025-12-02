class BillarManager {
    constructor() {
        this.mesas = [];
        this.init();
    }

    init() {
        this.crearMesas();
        this.setupEventListeners();
        this.actualizarMetricas();
        this.iniciarCronometros();
    }

    crearMesas() {
        // Crear 12 mesas de ejemplo
        for (let i = 1; i <= 12; i++) {
            this.mesas.push({
                id: i,
                numero: i,
                estado: i <= 5 ? 'ocupada' : 'disponible',
                tiempoInicio: i <= 5 ? Date.now() - (Math.floor(Math.random() * 60) * 60000) : null,
                jugador: i <= 5 ? `Jugador ${i}` : '',
                tipoJuego: i <= 5 ? ['pool', 'snooker', 'frances'][Math.floor(Math.random() * 3)] : ''
            });
        }
        this.renderMesas();
    }

    renderMesas() {
        const listaMesas = document.getElementById('lista-mesas');
        if (!listaMesas) return;
        
        listaMesas.innerHTML = '';

        this.mesas.forEach(mesa => {
            const tiempoTranscurrido = mesa.estado === 'ocupada' 
                ? this.formatearTiempo(Date.now() - mesa.tiempoInicio)
                : 'Disponible';

            const mesaElement = document.createElement('div');
            mesaElement.className = `table-item ${mesa.estado}`;
            mesaElement.innerHTML = `
                <div class="table-info">
                    <div class="table-number">Mesa ${mesa.numero}</div>
                    ${mesa.estado === 'ocupada' ? 
                        `<div class="time-elapsed">${tiempoTranscurrido}</div>
                         <div class="player-info">${mesa.jugador} - ${this.formatearTipoJuego(mesa.tipoJuego)}</div>` 
                        : ''
                    }
                </div>
                <button class="action-btn" 
                        onclick="billarManager.${mesa.estado === 'disponible' ? 'iniciarJuegoModal' : 'terminarJuego'}(${mesa.id})">
                    ${mesa.estado === 'disponible' ? 'Iniciar' : 'Finalizar'}
                </button>
                <span class="status-badge">${mesa.estado === 'ocupada' ? 'Ocupada' : 'Disponible'}</span>
            `;
            listaMesas.appendChild(mesaElement);
        });
    }

    formatearTipoJuego(tipo) {
        const juegos = {
            'pool': 'Pool (Bola 8)',
            'snooker': 'Snooker',
            'frances': 'Billar Francés'
        };
        return juegos[tipo] || tipo;
    }

    actualizarMetricas() {
        const mesasOcupadas = this.mesas.filter(m => m.estado === 'ocupada').length;
        
        // Actualizar contadores
        if (document.getElementById('mesas-ocupadas')) {
            document.getElementById('mesas-ocupadas').textContent = mesasOcupadas;
        }
        
        if (document.getElementById('clientes-activos')) {
            document.getElementById('clientes-activos').textContent = mesasOcupadas * 2; // 2 jugadores por mesa
        }
        
        // Calcular ingresos (ejemplo: $250 por mesa ocupada)
        if (document.getElementById('ingresos-hoy')) {
            const ingresos = mesasOcupadas * 250;
            document.getElementById('ingresos-hoy').textContent = `$${ingresos.toFixed(2)}`;
        }
        
        // Calcular tiempo promedio (ejemplo)
        if (document.getElementById('tiempo-promedio')) {
            const tiempoPromedio = mesasOcupadas > 0 ? 45 : 0;
            document.getElementById('tiempo-promedio').textContent = `${tiempoPromedio} min`;
        }
    }

    iniciarCronometros() {
        setInterval(() => {
            const hayMesasOcupadas = this.mesas.some(mesa => mesa.estado === 'ocupada');
            if (hayMesasOcupadas) {
                this.renderMesas();
            }
        }, 1000);
    }

    formatearTiempo(milisegundos) {
        if (!milisegundos) return '00:00:00';
        
        const segundos = Math.floor(milisegundos / 1000);
        const minutos = Math.floor(segundos / 60);
        const horas = Math.floor(minutos / 60);
        
        const segs = (segundos % 60).toString().padStart(2, '0');
        const mins = (minutos % 60).toString().padStart(2, '0');
        const hrs = horas.toString().padStart(2, '0');
        
        return `${hrs}:${mins}:${segs}`;
    }

    iniciarJuegoModal(mesaId) {
        const modal = document.getElementById('modal-nuevo-juego');
        const selectMesa = document.getElementById('mesa');
        
        if (!modal || !selectMesa) return;
        
        // Limpiar opciones anteriores
        selectMesa.innerHTML = '<option value="">Seleccione una mesa</option>';
        
        // Agregar solo mesas disponibles
        this.mesas
            .filter(mesa => mesa.estado === 'disponible')
            .forEach(mesa => {
                const option = document.createElement('option');
                option.value = mesa.id;
                option.textContent = `Mesa ${mesa.numero}`;
                if (mesa.id === mesaId) {
                    option.selected = true;
                }
                selectMesa.appendChild(option);
            });
        
        // Mostrar el modal
        modal.style.display = 'block';
        
        // Enfocar el campo de jugador
        const jugadorInput = document.getElementById('jugador');
        if (jugadorInput) jugadorInput.focus();
    }

    iniciarJuego(mesaId, jugador, tipoJuego) {
        const mesa = this.mesas.find(m => m.id === mesaId);
        if (mesa) {
            mesa.estado = 'ocupada';
            mesa.jugador = jugador;
            mesa.tipoJuego = tipoJuego;
            mesa.tiempoInicio = Date.now();
            
            this.renderMesas();
            this.actualizarMetricas();
            this.cerrarModal();
            this.mostrarNotificacion(`Juego iniciado en Mesa ${mesa.numero}`, 'success');
        }
    }

    terminarJuego(mesaId) {
        if (confirm('¿Está seguro de finalizar este juego?')) {
            const mesa = this.mesas.find(m => m.id === mesaId);
            if (mesa) {
                // Calcular el tiempo transcurrido
                const tiempoJuego = this.formatearTiempo(Date.now() - mesa.tiempoInicio);
                
                // Mostrar resumen del juego
                const mensaje = `Juego finalizado en Mesa ${mesa.numero}\n` +
                               `Jugador: ${mesa.jugador}\n` +
                               `Juego: ${this.formatearTipoJuego(mesa.tipoJuego)}\n` +
                               `Tiempo: ${tiempoJuego}`;
                
                // Reiniciar la mesa
                mesa.estado = 'disponible';
                mesa.jugador = '';
                mesa.tipoJuego = '';
                mesa.tiempoInicio = null;
                
                this.renderMesas();
                this.actualizarMetricas();
                this.mostrarNotificacion(mensaje, 'info');
            }
        }
    }

    cerrarModal() {
        const modal = document.getElementById('modal-nuevo-juego');
        if (modal) {
            modal.style.display = 'none';
        }
        const form = document.getElementById('form-nuevo-juego');
        if (form) {
            form.reset();
        }
    }

    mostrarNotificacion(mensaje, tipo = 'info') {
        // Crear notificación
        const notificacion = document.createElement('div');
        notificacion.className = `notificacion ${tipo}`;
        notificacion.textContent = mensaje;
        
        // Agregar al contenedor de notificaciones
        const contenedorNotificaciones = document.getElementById('notificaciones') || (() => {
            const div = document.createElement('div');
            div.id = 'notificaciones';
            document.body.appendChild(div);
            return div;
        })();
        
        contenedorNotificaciones.appendChild(notificacion);
        
        // Eliminar después de 5 segundos
        setTimeout(() => {
            notificacion.classList.add('mostrar');
            
            setTimeout(() => {
                notificacion.classList.remove('mostrar');
                setTimeout(() => notificacion.remove(), 300);
            }, 5000);
        }, 100);
    }

    setupEventListeners() {
        // Enviar formulario de nuevo juego
        const formNuevoJuego = document.getElementById('form-nuevo-juego');
        if (formNuevoJuego) {
            formNuevoJuego.addEventListener('submit', (e) => {
                e.preventDefault();
                
                const mesaId = parseInt(document.getElementById('mesa')?.value);
                const jugador = document.getElementById('jugador')?.value.trim();
                const tipoJuego = document.getElementById('tipo-juego')?.value;
                
                if (mesaId && jugador && tipoJuego) {
                    this.iniciarJuego(mesaId, jugador, tipoJuego);
                }
            });
        }
        
        // Botón de nuevo juego
        const btnNuevoJuego = document.getElementById('btn-nuevo-juego');
        if (btnNuevoJuego) {
            btnNuevoJuego.addEventListener('click', () => {
                this.iniciarJuegoModal();
            });
        }
        
        // Cerrar modal al hacer clic fuera del contenido
        window.addEventListener('click', (e) => {
            const modal = document.getElementById('modal-nuevo-juego');
            if (e.target === modal) {
                this.cerrarModal();
            }
        });
        
        // Cerrar modal con botón de cierre
        const closeButtons = document.getElementsByClassName('close');
        Array.from(closeButtons).forEach(btn => {
            btn.addEventListener('click', () => this.cerrarModal());
        });
    }
}

// Inicializar cuando el DOM esté completamente cargado
document.addEventListener('DOMContentLoaded', () => {
    window.billarManager = new BillarManager();
});
