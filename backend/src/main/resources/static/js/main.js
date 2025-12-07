/**
 * EmpleaConecta - Main JavaScript
 * Funciones globales de UI: alertas, confirmaciones, formularios, helpers de JSON y preferencias.
 */

// Cierre automático de alerts genéricas de Bootstrap a los 5 segundos
document.addEventListener('DOMContentLoaded', function() {
    const alerts = document.querySelectorAll('.alert:not(.alert-success):not(.alert-danger):not(.alert-warning):not(.alert-info)');
    alerts.forEach(function(alert) {
        setTimeout(function() {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });
});

// Confirmación genérica con SweetAlert2 (devuelve true/false)
async function confirmDelete(message, title = '¿Estás seguro?') {
    const result = await Swal.fire({
        title: title,
        text: message || '¿Estás seguro de que deseas eliminar este elemento?',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar',
        reverseButtons: true
    });
    return result.isConfirmed;
}

// Mensajes rápidos con SweetAlert2 (éxito / error / info / aviso)
// Meensaje de éxito
function showSuccess(message, title = '¡Éxito!') {
    if (typeof Swal === 'undefined') {
        alert(message);
        return;
    }
    Swal.fire({
        icon: 'success',
        title: title,
        text: message,
        timer: 3000,
        timerProgressBar: true,
        showConfirmButton: false,
        allowOutsideClick: true
    });
}

// Meensaje de error
function showError(message, title = 'Error') {
    if (typeof Swal === 'undefined') {
        alert(message);
        return;
    }
    Swal.fire({
        icon: 'error',
        title: title,
        text: message,
        confirmButtonColor: '#d33',
        allowOutsideClick: true
    });
}

// Meensaje de info
function showInfo(message, title = 'Información') {
    if (typeof Swal === 'undefined') {
        alert(message);
        return;
    }
    Swal.fire({
        icon: 'info',
        title: title,
        text: message,
        confirmButtonColor: '#3085d6',
        allowOutsideClick: true
    });
}

// Meensaje de aviso
function showWarning(message, title = 'Advertencia') {
    if (typeof Swal === 'undefined') {
        alert(message);
        return;
    }
    Swal.fire({
        icon: 'warning',
        title: title,
        text: message,
        confirmButtonColor: '#f39c12',
        allowOutsideClick: true
    });
}

// Confirmación de borrado desde onsubmit de formularios
function handleDeleteSubmit(event, message, title) {
    // Prevent form submission
    if (event) {
        event.preventDefault();
        event.stopPropagation();
        event.stopImmediatePropagation();
    }
    
    if (typeof Swal === 'undefined') {
        if (confirm(message || '¿Estás seguro de que deseas eliminar este elemento?')) {
            const form = event ? (event.target.tagName === 'FORM' ? event.target : event.target.closest('form')) : null;
            if (form) form.submit();
        }
        return false;
    }
    
    const form = event ? (event.target.tagName === 'FORM' ? event.target : event.target.closest('form')) : null;
    const confirmMessage = message || '¿Estás seguro de que deseas eliminar este elemento?';
    const confirmTitle = title || '¿Estás seguro?';
    
    Swal.fire({
        title: confirmTitle,
        text: confirmMessage,
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar',
        reverseButtons: true,
        allowOutsideClick: false,
        allowEscapeKey: true
    }).then((result) => {
        if (result.isConfirmed && form) {
            form.submit();
        }
    });
    
    return false;
}

// Confirmación específica para rechazo (botones con onclick)
function handleRejectClick(event) {
    // Prevent form submission
    if (event) {
        event.preventDefault();
        event.stopPropagation();
        event.stopImmediatePropagation();
    }
    
    if (typeof Swal === 'undefined') {
        if (confirm('¿Estás seguro de que deseas rechazar esta oferta?')) {
            const form = event ? event.target.closest('form') : null;
            if (form) form.submit();
        }
        return false;
    }
    
    const form = event ? event.target.closest('form') : null;
    
    Swal.fire({
        title: '¿Estás seguro?',
        text: '¿Estás seguro de que deseas rechazar esta oferta?',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, rechazar',
        cancelButtonText: 'Cancelar',
        reverseButtons: true,
        allowOutsideClick: false,
        allowEscapeKey: true
    }).then((result) => {
        if (result.isConfirmed && form) {
            form.submit();
        }
    });
    
    return false;
}

// Delegación global: formularios de borrado/rechazo + conversión de alerts : SweetAlert2
document.addEventListener('DOMContentLoaded', function() {
    setTimeout(function() {
        // Formularios con clase .delete-form
        document.addEventListener('submit', function(e) {
            const form = e.target;
            if (form && form.classList.contains('delete-form')) {
                e.preventDefault();
                e.stopPropagation();
                e.stopImmediatePropagation();
                
                const message = form.getAttribute('data-message') || '¿Estás seguro de que deseas eliminar este elemento?';
                
                if (typeof Swal !== 'undefined') {
                    Swal.fire({
                        title: '¿Estás seguro?',
                        text: message,
                        icon: 'warning',
                        showCancelButton: true,
                        confirmButtonColor: '#d33',
                        cancelButtonColor: '#3085d6',
                        confirmButtonText: 'Sí, eliminar',
                        cancelButtonText: 'Cancelar',
                        reverseButtons: true,
                        allowOutsideClick: false,
                        allowEscapeKey: true
                    }).then((result) => {
                        if (result.isConfirmed) {
                            // Create a new form submission without the event listener
                            const formData = new FormData(form);
                            const action = form.getAttribute('action');
                            const method = form.getAttribute('method') || 'post';
                            
                            // Create a temporary form to submit
                            const tempForm = document.createElement('form');
                            tempForm.method = method;
                            tempForm.action = action;
                            tempForm.style.display = 'none';
                            
                            // Copy all form data
                            for (let [key, value] of formData.entries()) {
                                const input = document.createElement('input');
                                input.type = 'hidden';
                                input.name = key;
                                input.value = value;
                                tempForm.appendChild(input);
                            }
                            
                            document.body.appendChild(tempForm);
                            tempForm.submit();
                        }
                    });
                } else {
                    if (confirm(message)) {
                        form.submit();
                    }
                }
                
                return false;
            }
        });
        
        // Formularios con clase .reject-form
        document.addEventListener('submit', function(e) {
            const form = e.target;
            if (form && form.classList.contains('reject-form')) {
                e.preventDefault();
                e.stopPropagation();
                e.stopImmediatePropagation();
                
                if (typeof Swal !== 'undefined') {
                    Swal.fire({
                        title: '¿Estás seguro?',
                        text: '¿Estás seguro de que deseas rechazar esta oferta?',
                        icon: 'warning',
                        showCancelButton: true,
                        confirmButtonColor: '#d33',
                        cancelButtonColor: '#3085d6',
                        confirmButtonText: 'Sí, rechazar',
                        cancelButtonText: 'Cancelar',
                        reverseButtons: true,
                        allowOutsideClick: false,
                        allowEscapeKey: true
                    }).then((result) => {
                        if (result.isConfirmed) {
                            const formData = new FormData(form);
                            const action = form.getAttribute('action');
                            const method = form.getAttribute('method') || 'post';
                            
                            const tempForm = document.createElement('form');
                            tempForm.method = method;
                            tempForm.action = action;
                            tempForm.style.display = 'none';
                            
                            for (let [key, value] of formData.entries()) {
                                const input = document.createElement('input');
                                input.type = 'hidden';
                                input.name = key;
                                input.value = value;
                                tempForm.appendChild(input);
                            }
                            
                            document.body.appendChild(tempForm);
                            tempForm.submit();
                        }
                    });
                } else {
                    if (confirm('¿Estás seguro de que deseas rechazar esta oferta?')) {
                        form.submit();
                    }
                }
                
                return false;
            }
        });
        
        // Convierte alerts de Bootstrap en modales SweetAlert2 (flash messages)
        const alerts = document.querySelectorAll('.alert-success:not([data-no-swal]), .alert-danger:not([data-no-swal]), .alert-warning:not([data-no-swal]), .alert-info:not([data-no-swal])');
        
        if (alerts.length > 0 && typeof Swal !== 'undefined') {
            alerts.forEach(function(alert) {
                const textSpan = alert.querySelector('span');
                let message = textSpan ? textSpan.textContent.trim() : alert.textContent.trim();
                
                message = message.replace(/×/g, '').trim();
                
                if (message) {
                    if (alert.classList.contains('alert-success')) {
                        showSuccess(message);
                    } else if (alert.classList.contains('alert-danger')) {
                        showError(message);
                    } else if (alert.classList.contains('alert-warning')) {
                        showWarning(message);
                    } else if (alert.classList.contains('alert-info')) {
                        showInfo(message);
                    }
                    alert.remove();
                }
            });
        }
    }, 200);
});

// Muestra carga spinner
function showLoading() {
    const spinner = document.createElement('div');
    spinner.className = 'spinner-overlay';
    spinner.innerHTML = '<div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div>';
    document.body.appendChild(spinner);
}

function hideLoading() {
    const spinner = document.querySelector('.spinner-overlay');
    if (spinner) {
        spinner.remove();
    }
}

// Validación genérica de formulario usando HTML5
function validateForm(formId) {
    const form = document.getElementById(formId);
    if (!form) return false;
    
    if (!form.checkValidity()) {
        form.classList.add('was-validated');
        return false;
    }
    return true;
}

// Evita búsquedas vacías
const searchForm = document.getElementById('searchForm');
if (searchForm) {
    searchForm.addEventListener('submit', function(e) {
        const keyword = document.getElementById('keyword');
        if (keyword && keyword.value.trim() === '') {
            e.preventDefault();
            keyword.focus();
        }
    });
}

// Inicialización de Tooltips
const tooltipTriggerList = document.querySelectorAll('[data-bs-toggle="tooltip"]');
const tooltipList = [...tooltipTriggerList].map(tooltipTriggerEl => new bootstrap.Tooltip(tooltipTriggerEl));

// Inicialización de Popovers 
const popoverTriggerList = document.querySelectorAll('[data-bs-toggle="popover"]');
const popoverList = [...popoverTriggerList].map(popoverTriggerEl => new bootstrap.Popover(popoverTriggerEl));

// Botón de “volver arriba” con scroll suave
const scrollToTopBtn = document.getElementById('scrollToTop');
if (scrollToTopBtn) {
    window.addEventListener('scroll', function() {
        if (window.pageYOffset > 300) {
            scrollToTopBtn.style.display = 'block';
        } else {
            scrollToTopBtn.style.display = 'none';
        }
    });
    
    scrollToTopBtn.addEventListener('click', function() {
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });
    });
}

// Contador de caracteres para textareas con maxlength
const textareas = document.querySelectorAll('textarea[maxlength]');
textareas.forEach(function(textarea) {
    const maxLength = textarea.getAttribute('maxlength');
    const counter = document.createElement('div');
    counter.className = 'text-muted small text-end mt-1';
    counter.textContent = `0 / ${maxLength}`;
    textarea.parentNode.insertBefore(counter, textarea.nextSibling);
    
    textarea.addEventListener('input', function() {
        const currentLength = textarea.value.length;
        counter.textContent = `${currentLength} / ${maxLength}`;
        
        if (currentLength >= maxLength) {
            counter.classList.add('text-danger');
        } else {
            counter.classList.remove('text-danger');
        }
    });
});

// Actualiza etiqueta de inputs de archivo personalizados
const fileInputs = document.querySelectorAll('.custom-file-input');
fileInputs.forEach(function(input) {
    input.addEventListener('change', function(e) {
        const fileName = e.target.files[0]?.name || 'Seleccionar archivo...';
        const label = input.nextElementSibling;
        if (label) {
            label.textContent = fileName;
        }
    });
});

// Toggle de visibilidad de contraseña para elementos con .password-toggle
const passwordToggles = document.querySelectorAll('.password-toggle');
passwordToggles.forEach(function(toggle) {
    toggle.addEventListener('click', function() {
        const input = document.getElementById(this.getAttribute('data-target'));
        if (input) {
            const type = input.getAttribute('type') === 'password' ? 'text' : 'password';
            input.setAttribute('type', type);
            
            const icon = this.querySelector('i');
            if (icon) {
                icon.classList.toggle('fa-eye');
                icon.classList.toggle('fa-eye-slash');
            }
        }
    });
});

// Visualización de habilidades seleccionadas como badges
const skillsSelect = document.getElementById('skillsSelect');
if (skillsSelect) {
    skillsSelect.addEventListener('change', function() {
        const selectedOptions = Array.from(this.selectedOptions);
        const skillsContainer = document.getElementById('selectedSkills');
        
        if (skillsContainer) {
            skillsContainer.innerHTML = '';
            selectedOptions.forEach(function(option) {
                const badge = document.createElement('span');
                badge.className = 'badge bg-primary me-2 mb-2';
                badge.textContent = option.text;
                skillsContainer.appendChild(badge);
            });
        }
    });
}

// Utilidades JSON + localStorage
const JSONUtils = {
    async loadJSONFile(filePath) {
        try {
            const response = await fetch(filePath);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const jsonText = await response.text();
            return JSON.parse(jsonText);
        } catch (error) {
            throw error;
        }
    },
    
    saveToLocalStorage(key, data) {
        try {
            const jsonString = JSON.stringify(data);
            localStorage.setItem(key, jsonString);
            return true;
        } catch (error) {
            return false;
        }
    },
    
    loadFromLocalStorage(key, defaultValue = null) {
        try {
            const jsonString = localStorage.getItem(key);
            if (jsonString === null) {
                return defaultValue;
            }
            return JSON.parse(jsonString);
        } catch (error) {
            return defaultValue;
        }
    },
    
    removeFromLocalStorage(key) {
        try {
            localStorage.removeItem(key);
            return true;
        } catch (error) {
            return false;
        }
    }
};

// Gestión de preferencias de usuario en localStorage
const UserPreferences = {
    savePreferences(preferences) {
        return JSONUtils.saveToLocalStorage('empleaconecta_preferences', preferences);
    },
    
    loadPreferences() {
        return JSONUtils.loadFromLocalStorage('empleaconecta_preferences', {
            theme: 'light',
            language: 'es',
            notifications: true,
            savedFilters: {}
        });
    },
    
    saveSearchFilters(filters) {
        const preferences = this.loadPreferences();
        preferences.savedFilters = filters;
        return this.savePreferences(preferences);
    },
    
    loadSearchFilters() {
        const preferences = this.loadPreferences();
        return preferences.savedFilters || {};
    },
    
    clearPreferences() {
        return JSONUtils.removeFromLocalStorage('empleaconecta_preferences');
    }
};

// AJAX
async function fetchAPI(url, options = {}) {
    try {
        if (options.body && typeof options.body === 'object') {
            options.body = JSON.stringify(options.body);
        }
        
        const response = await fetch(url, {
            ...options,
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            }
        });
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const jsonText = await response.text();
        return JSON.parse(jsonText);
    } catch (error) {
        throw error;
    }
}

// Versión alternativa de toggle de contraseña por id de input + icono
function togglePasswordVisibility(inputId, iconId) {
    const passwordInput = document.getElementById(inputId);
    const toggleIcon = document.getElementById(iconId);
    
    if (passwordInput && toggleIcon) {
        if (passwordInput.type === 'password') {
            passwordInput.type = 'text';
            toggleIcon.classList.remove('fa-eye');
            toggleIcon.classList.add('fa-eye-slash');
        } else {
            passwordInput.type = 'password';
            toggleIcon.classList.remove('fa-eye-slash');
            toggleIcon.classList.add('fa-eye');
        }
    }
}


