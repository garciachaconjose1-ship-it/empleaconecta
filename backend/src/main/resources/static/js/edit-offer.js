
// Inicializa toda la lógica de la pantalla de edición de oferta
window.addEventListener('load', function() {
	// Carga y aplica datos desde JSON (ubicaciones, modalidades, contratos, educación)
	const loadJSONData = async function() {
		// JSONUtils viene de main.js; si aún no está disponible, reintenta
		if (typeof JSONUtils === 'undefined') {
			setTimeout(loadJSONData, 200);
			return;
		}

		try {
			// Carga de fichero de configuración con ubicaciones y catálogos
			const jsonData = await JSONUtils.loadJSONFile('/data/locations.json');

			// Referencias a elementos del DOM para ubicación
			const locationInput = document.getElementById('location');
			const locationDropdown = document.getElementById('locationDropdown');
			const locationError = document.getElementById('locationError');
			let allLocations = jsonData.locations || [];

			// --- Validación de ubicación --
			// Valida que la ubicación no esté vacía y exista en el catálogo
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

			// Muestra mensaje de error asociado al campo de ubicación
			function showLocationError(message) {
				locationError.textContent = message;
				locationError.style.display = 'block';
			}

			// Oculta mensaje de error de ubicación
			function hideLocationError() {
				locationError.style.display = 'none';
			}
			
			// Filtra la lista de ubicaciones según el texto introducido
			function filterLocations(query) {
				if (!query || query.trim() === '') {
					return allLocations.slice(0, 10); // Sin filtro: se muestran las primeras 10
				}
				const lowerQuery = query.toLowerCase();
				return allLocations.filter(function(location) {
					return location.toLowerCase().includes(lowerQuery);
				}).slice(0, 10); 
			}

			// Rellena y muestra el dropdown con las ubicaciones filtradas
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
						// Al seleccionar una ubicación, se copia al input y se valida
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

			// Oculta el dropdown con pequeño retardo para permitir clics
			function hideLocationDropdown() {
				setTimeout(function() {
					locationDropdown.style.display = 'none';
				}, 200);
			}

			// Eventos de interacción con el campo de ubicación
			locationInput.addEventListener('input', function() {
				showLocationDropdown(this.value);
				 // Mientras el usuario escribe, se limpia el estado de validación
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
				// Validar cuando el usuario sale del campo
				validateLocation(this.value);
			});

			// Evita que el dropdown se cierre al hacer clic en su interior
			locationDropdown.addEventListener('mousedown', function(e) {
				e.preventDefault();
			});

			// Se expone la lista globalmente para validaciones en submit
			window.allLocations = allLocations;

			
			const workModeSelect = document.getElementById('workMode');
			if (workModeSelect && jsonData.workModes) {
				// Guarda el texto de la opción por defecto antes de limpiar
				const defaultText = workModeSelect.querySelector('option[value=""]')?.textContent || 'Selecciona';
				workModeSelect.innerHTML = '';

				// Opción por defecto
				const defaultOpt = document.createElement('option');
				defaultOpt.value = '';
				defaultOpt.textContent = defaultText;
				workModeSelect.appendChild(defaultOpt);

				 // Opciones obtenidas del JSON (valores finales de negocio)
				jsonData.workModes.forEach(function(workMode) {
					const option = document.createElement('option');
					// Guardar el valor del JSON directamente (sin códigos)
					option.value = workMode;
					option.textContent = workMode;
					workModeSelect.appendChild(option);
				});

				// Normaliza valores antiguos de BBDD a los nuevos textos del JSON
				const currentWorkMode = workModeSelect.value;
				if (currentWorkMode === 'REMOTE' || currentWorkMode === 'Remoto') {
					workModeSelect.value = 'Teletrabajo';
				} else if (currentWorkMode === 'ONSITE' || currentWorkMode === 'Presencial') {
					workModeSelect.value = 'Presencial';
				} else if (currentWorkMode === 'HYBRID' || currentWorkMode === 'Híbrido') {
					workModeSelect.value = 'Híbrido';
				}
			}

			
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
					option.value = contractType;
					option.textContent = contractType;
					contractTypeSelect.appendChild(option);
				});

				// Convertir valores antiguos (códigos) a valores nuevos del JSON al cargar
				const currentContractType = contractTypeSelect.value;
				if (currentContractType === 'FULL_TIME') {
					contractTypeSelect.value = 'Indefinido';
				} else if (currentContractType === 'PART_TIME' || currentContractType === 'Temporal') {
					contractTypeSelect.value = 'Temporal por circunstancias de la producción';
				} else if (currentContractType === 'CONTRACT' || currentContractType === 'Por obra o servicio') {
					contractTypeSelect.value = 'Temporal por circunstancias de la producción';
				} else if (currentContractType === 'INTERNSHIP' || currentContractType === 'Prácticas') {
					contractTypeSelect.value = 'Formativo para la obtención de práctica profesional';
				}
			}

			const educationDatalist = document.getElementById('educationOptions');
			if (educationDatalist && jsonData.educationLevels) {
				educationDatalist.innerHTML = '';
				jsonData.educationLevels.forEach(function(education) {
					const option = document.createElement('option');
					option.value = education;
					educationDatalist.appendChild(option);
				});
			}

			// Guarda JSON en almacen local
			JSONUtils.saveToLocalStorage('empleaconecta_locations_data', jsonData);
		} catch (error) {
			// si falla el fetch, intenta cargar datos desde localStorage
			if (typeof JSONUtils !== 'undefined') {
				const cachedData = JSONUtils.loadFromLocalStorage('empleaconecta_locations_data');
				if (cachedData) {
					// Reutiliza prácticamente la misma lógica, pero con cachedData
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
						// Validate on blur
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

						// Convertir valores antiguos (códigos) a valores nuevos del JSON al cargar
						const currentContractType = contractTypeSelect.value;
						if (currentContractType === 'FULL_TIME') {
							contractTypeSelect.value = 'Indefinido';
						} else if (currentContractType === 'PART_TIME' || currentContractType === 'Temporal') {
							contractTypeSelect.value = 'Temporal por circunstancias de la producción';
						} else if (currentContractType === 'CONTRACT' || currentContractType === 'Por obra o servicio') {
							contractTypeSelect.value = 'Temporal por circunstancias de la producción';
						} else if (currentContractType === 'INTERNSHIP' || currentContractType === 'Prácticas') {
							contractTypeSelect.value = 'Formativo para la obtención de práctica profesional';
						}
					}
				}
			}
		}
	};

    // Lanzamos la carga de datos tras un pequeño delay (por si el DOM o JSONUtils tardan)
	setTimeout(loadJSONData, 500);

	// --- Validación global del formulario de oferta ---
	const offerForm = document.getElementById('offerForm');
	if (offerForm) {
		// Validación de ubicación reutilizada en el submit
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

		offerForm.addEventListener('submit', function(e) {
			e.preventDefault();
			e.stopPropagation();

			let isValid = true;

			// Validación de ubicación antes de enviar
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

			// Validación genérica de todos los campos required
			const requiredFields = offerForm.querySelectorAll('[required]');
			requiredFields.forEach(function(field) {
				if (!field.value || field.value.trim() === '') {
					field.classList.add('is-invalid');
					field.classList.remove('is-valid');
					isValid = false;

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

			// Validación de rango salarial coherente (min <= max)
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

		 // Validación en tiempo real para campos required (excepto location, que tiene lógica propia)
		const requiredFields = offerForm.querySelectorAll('[required]');
		requiredFields.forEach(function(field) {
			if (field.id === 'location') {
				// Location validation is handled separately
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
