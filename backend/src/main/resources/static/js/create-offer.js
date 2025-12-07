// Ejecuta la inicialización cuando toda la página y sus recursos han cargado
window.addEventListener('load', function() {
    // Función principal que carga el JSON y rellena selects/autocompletado
    const loadJSONData = async function() {
		// Si JSONUtils aún no está cargado, reintenta en 200 ms
        if (typeof JSONUtils === 'undefined') {
            setTimeout(loadJSONData, 200);
            return;
        }
        
        try {
			// Cargar archivo JSON con ubicaciones, modalidades, contratos y educación
            const jsonData = await JSONUtils.loadJSONFile('/data/locations.json');
            
            // Referencias principales
            const locationInput = document.getElementById('location');
            const locationDropdown = document.getElementById('locationDropdown');
            const locationError = document.getElementById('locationError');
			// Lista completa de ubicaciones
            let allLocations = jsonData.locations || [];
            
            // ---- VALIDACIÓN DE UBICACIÓN ----
            function validateLocation(locationValue) {
                if (!locationValue || locationValue.trim() === '') {
                    showLocationError('La ubicación es obligatoria');
                    locationInput.classList.add('is-invalid');
                    return false;
                }
                
                const trimmedValue = locationValue.trim();
                const isValid = allLocations.some(function(loc) {
                    return loc.toLowerCase() === trimmedValue.toLowerCase();
                });
                
                if (!isValid) {
                    showLocationError('La ubicación debe estar en la lista de ubicaciones válidas');
                    locationInput.classList.add('is-invalid');
                    return false;
                }
                
                hideLocationError();
                locationInput.classList.remove('is-invalid');
                locationInput.classList.add('is-valid');
                return true;
            }
            
            // Función para mostrar la locaclización del error
            function showLocationError(message) {
                locationError.textContent = message;
                locationError.style.display = 'block';
            }
            
            function hideLocationError() {
                locationError.style.display = 'none';
            }
            
			// ---- FILTRADO Y AUTOCOMPLETADO ----

			// Filtra ubicaciones según el texto introducido
			
            function filterLocations(query) {
                if (!query || query.trim() === '') {
                    return allLocations.slice(0, 10); 
                }
                const lowerQuery = query.toLowerCase();
                return allLocations.filter(function(location) {
                    return location.toLowerCase().includes(lowerQuery);
                }).slice(0, 10); 
            }
            
            // Muestra el dropdown con resultados filtrados
            function showLocationDropdown(query) {
                const filtered = filterLocations(query);
                locationDropdown.innerHTML = '';
                
                if (filtered.length === 0) {
                    const noResults = document.createElement('div');
                    noResults.className = 'dropdown-item-text text-muted';
                    noResults.textContent = 'No se encontraron resultados';
                    locationDropdown.appendChild(noResults);
                } else {
                    filtered.forEach(function(location) {
                        const item = document.createElement('a');
                        item.className = 'dropdown-item';
                        item.href = '#';
                        item.textContent = location;
                        item.addEventListener('click', function(e) {
                            e.preventDefault();
                            locationInput.value = location;
                            locationDropdown.style.display = 'none';
                            validateLocation(location);
                        });
                        locationDropdown.appendChild(item);
                    });
                }
                
                locationDropdown.style.display = 'block';
            }
            
			// Oculta el dropdown con un pequeño retardo
            function hideLocationDropdown() {
                setTimeout(function() {
                    locationDropdown.style.display = 'none';
                }, 200);
            }
            
            // ---- EVENTOS DE AUTOCOMPLETADO ----
            locationInput.addEventListener('input', function() {
                showLocationDropdown(this.value);
                locationInput.classList.remove('is-invalid', 'is-valid');
                hideLocationError();
            });
            
            locationInput.addEventListener('focus', function() {
                if (this.value) {
                    showLocationDropdown(this.value);
                } else {
                    showLocationDropdown('');
                }
            });
            
            locationInput.addEventListener('blur', function() {
                hideLocationDropdown();
                validateLocation(this.value);
            });
            
            locationDropdown.addEventListener('mousedown', function(e) {
                e.preventDefault();
            });
            
            // Exponer ubicaciones globalmente para validación del formulario
            window.allLocations = allLocations;
            
            // ---- RELLENAR SELECT DE MODALIDAD DE TRABAJO ----
            const workModeSelect = document.getElementById('workMode');
            if (workModeSelect && jsonData.workModes) {
                
                const defaultText = workModeSelect.querySelector('option[value=""]')?.textContent || 'Selecciona';
                workModeSelect.innerHTML = '';
                
                const defaultOpt = document.createElement('option');
                defaultOpt.value = '';
                defaultOpt.textContent = defaultText;
                workModeSelect.appendChild(defaultOpt);
                
                // guardar valores directamente del JSON
                jsonData.workModes.forEach(function(workMode) {
                    const option = document.createElement('option');
                    // Guardar el valor del JSON directamente (sin códigos)
                    option.value = workMode;
                    option.textContent = workMode;
                    workModeSelect.appendChild(option);
                });
            }
            
            // ---- RELLENAR SELECT DE TIPO DE CONTRATO ---
            const contractTypeSelect = document.getElementById('contractType');
            if (contractTypeSelect && jsonData.contractTypes) {
                const defaultText = contractTypeSelect.querySelector('option[value=""]')?.textContent || 'Selecciona';
                contractTypeSelect.innerHTML = '';
                
                const defaultOpt = document.createElement('option');
                defaultOpt.value = '';
                defaultOpt.textContent = defaultText;
                contractTypeSelect.appendChild(defaultOpt);
                
                jsonData.contractTypes.forEach(function(contractType) {
                    const option = document.createElement('option');
                    // Guardar el valor del JSON directamente (sin códigos)
                    option.value = contractType;
                    option.textContent = contractType;
                    contractTypeSelect.appendChild(option);
                });
            }
			// ---- RELLENAR EDUCACIÓN ----
            const educationDatalist = document.getElementById('educationOptions');
            if (educationDatalist && jsonData.educationLevels) {
                educationDatalist.innerHTML = '';
                jsonData.educationLevels.forEach(function(education) {
                    const option = document.createElement('option');
                    option.value = education;
                    educationDatalist.appendChild(option);
                });
            }
            
			// Guarda datos en caché para modo offline
            JSONUtils.saveToLocalStorage('empleaconecta_locations_data', jsonData);
        } catch (error) {
			// Si falla la carga desde archivo → intentar desde localStorage
            if (typeof JSONUtils !== 'undefined') {
                const cachedData = JSONUtils.loadFromLocalStorage('empleaconecta_locations_data');
                if (cachedData) {
                    const locationInput = document.getElementById('location');
                    const locationDropdown = document.getElementById('locationDropdown');
                    const locationError = document.getElementById('locationError');
                    let allLocations = cachedData.locations || [];
                    
                    window.allLocations = allLocations;
                    
                    function validateLocation(locationValue) {
                        if (!locationValue || locationValue.trim() === '') {
                            showLocationError('La ubicación es obligatoria');
                            locationInput.classList.add('is-invalid');
                            return false;
                        }
                        
                        const trimmedValue = locationValue.trim();
                        const isValid = allLocations.some(function(loc) {
                            return loc.toLowerCase() === trimmedValue.toLowerCase();
                        });
                        
                        if (!isValid) {
                            showLocationError('La ubicación debe estar en la lista de ubicaciones válidas');
                            locationInput.classList.add('is-invalid');
                            return false;
                        }
                        
                        hideLocationError();
                        locationInput.classList.remove('is-invalid');
                        locationInput.classList.add('is-valid');
                        return true;
                    }
                    
                    function showLocationError(message) {
                        locationError.textContent = message;
                        locationError.style.display = 'block';
                    }
                    
                    function hideLocationError() {
                        locationError.style.display = 'none';
                    }
                    
                    function filterLocations(query) {
                        if (!query || query.trim() === '') {
                            return allLocations.slice(0, 10);
                        }
                        const lowerQuery = query.toLowerCase();
                        return allLocations.filter(function(location) {
                            return location.toLowerCase().includes(lowerQuery);
                        }).slice(0, 10);
                    }
                    
                    function showLocationDropdown(query) {
                        const filtered = filterLocations(query);
                        locationDropdown.innerHTML = '';
                        
                        if (filtered.length === 0) {
                            const noResults = document.createElement('div');
                            noResults.className = 'dropdown-item-text text-muted';
                            noResults.textContent = 'No se encontraron resultados';
                            locationDropdown.appendChild(noResults);
                        } else {
                            filtered.forEach(function(location) {
                                const item = document.createElement('a');
                                item.className = 'dropdown-item';
                                item.href = '#';
                                item.textContent = location;
                                item.addEventListener('click', function(e) {
                                    e.preventDefault();
                                    locationInput.value = location;
                                    locationDropdown.style.display = 'none';
                                    validateLocation(location);
                                });
                                locationDropdown.appendChild(item);
                            });
                        }
                        
                        locationDropdown.style.display = 'block';
                    }
                    
                    function hideLocationDropdown() {
                        setTimeout(function() {
                            locationDropdown.style.display = 'none';
                        }, 200);
                    }
                    
                    locationInput.addEventListener('input', function() {
                        showLocationDropdown(this.value);
                    });
                    
                    locationInput.addEventListener('focus', function() {
                        if (this.value) {
                            showLocationDropdown(this.value);
                        } else {
                            showLocationDropdown('');
                        }
                    });
                    
                    locationInput.addEventListener('blur', function() {
                        hideLocationDropdown();
                        validateLocation(this.value);
                    });
                    
                    locationInput.addEventListener('input', function() {
                        locationInput.classList.remove('is-invalid', 'is-valid');
                        hideLocationError();
                    });
                    
                    locationDropdown.addEventListener('mousedown', function(e) {
                        e.preventDefault();
                    });
                    
                    const contractTypeSelect = document.getElementById('contractType');
                    if (contractTypeSelect && cachedData.contractTypes) {
                        const defaultText = 'Selecciona';
                        contractTypeSelect.innerHTML = '';
                        const defaultOpt = document.createElement('option');
                        defaultOpt.value = '';
                        defaultOpt.textContent = defaultText;
                        contractTypeSelect.appendChild(defaultOpt);
                        
                        cachedData.contractTypes.forEach(function(contractType) {
                            const option = document.createElement('option');
                            // Guardar el valor del JSON directamente (sin códigos)
                            option.value = contractType;
                            option.textContent = contractType;
                            contractTypeSelect.appendChild(option);
                        });
                    }
                }
            }
        }
    };
    
	// Retraso para asegurar que el DOM esté totalmente listo
    setTimeout(loadJSONData, 500);
    
    // ---- VALIDACIÓN DEL FORMULARIO COMPLETO ----
    const offerForm = document.getElementById('offerForm');
    if (offerForm) {
        // Validación de ubicación basada en lista global
        function validateLocation(locationValue) {
            if (!window.allLocations) {
                return false;
            }
            
            if (!locationValue || locationValue.trim() === '') {
                return false;
            }
            
            const trimmedValue = locationValue.trim();
            return window.allLocations.some(function(loc) {
                return loc.toLowerCase() === trimmedValue.toLowerCase();
            });
        }
		// Validación al enviar el formulario
        offerForm.addEventListener('submit', function(e) {
            e.preventDefault();
            e.stopPropagation();
            
            let isValid = true;
            
            // Validación de ubicación
            const locationInput = document.getElementById('location');
            const locationError = document.getElementById('locationError');
            if (locationInput) {
                if (!locationInput.value || locationInput.value.trim() === '') {
                    locationInput.classList.add('is-invalid');
                    locationError.textContent = 'La ubicación es obligatoria';
                    locationError.style.display = 'block';
                    isValid = false;
                } else if (!validateLocation(locationInput.value)) {
                    locationInput.classList.add('is-invalid');
                    locationError.textContent = 'La ubicación debe estar en la lista de ubicaciones válidas';
                    locationError.style.display = 'block';
                    isValid = false;
                } else {
                    locationInput.classList.remove('is-invalid');
                    locationInput.classList.add('is-valid');
                    locationError.style.display = 'none';
                }
            }
            
            // Validación de todos los campos required
            const requiredFields = offerForm.querySelectorAll('[required]');
            requiredFields.forEach(function(field) {
                if (!field.value || field.value.trim() === '') {
                    field.classList.add('is-invalid');
                    field.classList.remove('is-valid');
                    isValid = false;
                    
                    // Mensaje de error
                    let errorDiv = field.parentElement.querySelector('.invalid-feedback');
                    if (!errorDiv || errorDiv.id === 'locationError') {
                        errorDiv = document.createElement('div');
                        errorDiv.className = 'invalid-feedback';
                        field.parentElement.appendChild(errorDiv);
                    }
                    errorDiv.textContent = 'Este campo es obligatorio';
                    errorDiv.style.display = 'block';
                } else {
                    field.classList.remove('is-invalid');
                    field.classList.add('is-valid');
                    
                    const errorDiv = field.parentElement.querySelector('.invalid-feedback');
                    if (errorDiv && errorDiv.id !== 'locationError') {
                        errorDiv.style.display = 'none';
                    }
                }
            });
            
			// Validación de rango de salario
            const salaryMin = document.getElementById('salaryMin');
            const salaryMax = document.getElementById('salaryMax');
            if (salaryMin && salaryMax && salaryMin.value && salaryMax.value) {
                if (parseFloat(salaryMin.value) > parseFloat(salaryMax.value)) {
                    salaryMin.classList.add('is-invalid');
                    salaryMax.classList.add('is-invalid');
                    
                    let errorDiv = salaryMin.parentElement.querySelector('.invalid-feedback');
                    if (!errorDiv) {
                        errorDiv = document.createElement('div');
                        errorDiv.className = 'invalid-feedback';
                        salaryMin.parentElement.appendChild(errorDiv);
                    }
                    errorDiv.textContent = 'El salario mínimo no puede ser mayor que el máximo';
                    errorDiv.style.display = 'block';
                    isValid = false;
                } else {
                    salaryMin.classList.remove('is-invalid');
                    salaryMax.classList.remove('is-invalid');
                    const errorDiv = salaryMin.parentElement.querySelector('.invalid-feedback');
                    if (errorDiv) {
                        errorDiv.style.display = 'none';
                    }
                }
            }
			// Si todo está OK, se envía
            if (isValid) {
                offerForm.submit();
            } else {
                const firstError = offerForm.querySelector('.is-invalid');
                if (firstError) {
                    firstError.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    firstError.focus();
                }
            }
            
            offerForm.classList.add('was-validated');
        });
        
        // Validación en tiempo real para campos obligatorios
        const requiredFields = offerForm.querySelectorAll('[required]');
        requiredFields.forEach(function(field) {
            if (field.id === 'location') {
                return;
            }
            
            field.addEventListener('blur', function() {
                if (!this.value || this.value.trim() === '') {
                    this.classList.add('is-invalid');
                    this.classList.remove('is-valid');
                    
                    let errorDiv = this.parentElement.querySelector('.invalid-feedback');
                    if (!errorDiv) {
                        errorDiv = document.createElement('div');
                        errorDiv.className = 'invalid-feedback';
                        this.parentElement.appendChild(errorDiv);
                    }
                    errorDiv.textContent = 'Este campo es obligatorio';
                    errorDiv.style.display = 'block';
                } else {
                    this.classList.remove('is-invalid');
                    this.classList.add('is-valid');
                    
                    const errorDiv = this.parentElement.querySelector('.invalid-feedback');
                    if (errorDiv) {
                        errorDiv.style.display = 'none';
                    }
                }
            });
            
            field.addEventListener('input', function() {
                if (this.value && this.value.trim() !== '') {
                    this.classList.remove('is-invalid');
                    this.classList.add('is-valid');
                    
                    const errorDiv = this.parentElement.querySelector('.invalid-feedback');
                    if (errorDiv) {
                        errorDiv.style.display = 'none';
                    }
                }
            });
        });
    }
});