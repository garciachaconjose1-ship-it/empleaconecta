let questionCounter = 0;
// Añade un bloque de pregunta al formulario dinámicamente
function addQuestion() {
	questionCounter++;
	const container = document.getElementById('questionsContainer');
	const questionDiv = document.createElement('div');
	questionDiv.className = 'question-item';
	questionDiv.id = `question-${questionCounter}`;

	questionDiv.innerHTML = `
        <div class="question-header">
            <h6 class="mb-0">Pregunta #${questionCounter}</h6>
            <button type="button" class="btn btn-sm btn-danger" onclick="removeQuestion(${questionCounter})">
                <i class="fas fa-trash"></i>
            </button>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label class="form-label">ID de la Pregunta *</label>
                <input type="text" class="form-control" name="questionIds" 
                       value="q${questionCounter}" required placeholder="q1, q2, etc.">
            </div>
            <div class="col-md-6 mb-3">
                <label class="form-label">Tipo de Pregunta *</label>
                <select class="form-select question-type" name="questionTypes" 
                        onchange="updateQuestionType(${questionCounter})" required>
                    <option value="">Selecciona...</option>
                    <option value="TEXT">Texto Libre</option>
                    <option value="MULTIPLE_CHOICE">Opción Múltiple</option>
                    <option value="SCALE">Escala Numérica</option>
                    <option value="YES_NO">Sí/No</option>
                </select>
            </div>
        </div>
        <div class="mb-3">
            <label class="form-label">Texto de la Pregunta *</label>
            <input type="text" class="form-control" name="questionTexts" 
                   required placeholder="Escribe la pregunta aquí...">
        </div>
        <div class="mb-3">
            <div class="form-check">
                <input class="form-check-input" type="checkbox" 
                       name="questionRequireds" value="true" id="required-${questionCounter}">
                <label class="form-check-label" for="required-${questionCounter}">
                    Pregunta requerida
                </label>
            </div>
        </div>
        <div class="question-options" id="options-${questionCounter}" style="display: none;">
            <label class="form-label">Opciones (una por línea)</label>
            <textarea class="form-control" rows="3" 
                      name="questionOptions" 
                      placeholder="Opción 1&#10;Opción 2&#10;Opción 3"></textarea>
            <small class="form-text text-muted">Escribe cada opción en una línea separada</small>
        </div>
        <div class="question-scale" id="scale-${questionCounter}" style="display: none;">
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label">Valor Mínimo</label>
                    <input type="number" class="form-control" 
                           name="questionMinValues" value="1">
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label">Valor Máximo</label>
                    <input type="number" class="form-control" 
                           name="questionMaxValues" value="10">
                </div>
            </div>
        </div>
    `;

	container.appendChild(questionDiv);
}

// Elimina una pregunta concreta del DOM

function removeQuestion(id) {
	const questionDiv = document.getElementById(`question-${id}`);
	if (questionDiv) {
		questionDiv.remove();
	}
}
// Actualiza la visibilidad de opciones/escala según el tipo de pregunta
function updateQuestionType(questionId) {
	const select = document.querySelector(`#question-${questionId} .question-type`);
	const optionsDiv = document.getElementById(`options-${questionId}`);
	const scaleDiv = document.getElementById(`scale-${questionId}`);

	if (select.value === 'MULTIPLE_CHOICE') {
		optionsDiv.style.display = 'block';
		scaleDiv.style.display = 'none';
	} else if (select.value === 'SCALE') {
		optionsDiv.style.display = 'none';
		scaleDiv.style.display = 'block';
	} else {
		optionsDiv.style.display = 'none';
		scaleDiv.style.display = 'none';
	}
}

// Inicializa el formulario con la primera pregunta al cargar la página
document.addEventListener('DOMContentLoaded', function() {
	addQuestion();
});