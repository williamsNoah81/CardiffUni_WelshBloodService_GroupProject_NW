// Main container and add quesiton button
const questionContainer = document.getElementById('question-container');
const addQuestionBtn = document.getElementById('add-question');

// Add question when the button is clicked
addQuestionBtn.addEventListener('click', (e) => {
    addQuestion();
    updateAllBranchDropdowns();
});

// Let the info box auto expand as the user types
document.addEventListener('input', function (e) {
    if (e.target.classList.contains("question-info")){
        e.target.style.height = "auto";
        e.target.style.height = (e.target.scrollHeight) + "px";
    }
})

// Start with one question
addQuestion();

function addQuestion() {
    const questionNumber = questionContainer.children.length + 1;

    // Creaye question card
    const card = document.createElement("div");
    card.className = "question-card";
    card.dataset.questionID = questionNumber;
    card.innerHTML =`
        <div class="question-header">
            <span class="question-number">${questionNumber}.</span>
            <input type="text" class="question-input" placeholder="Enter question">
            <button type="button" class="delete-question">X</button>  
        </div>
        <div class="info-row">
            <button type="button" class="toggle-info"> Add info</button>
            <textarea class="question-info" placeholder="Enter info (optional)"></textarea>
        </div>
        <div class="answers-container"></div>
        <button type="button" class="add-answer">Add Answer</button>
    `;
    questionContainer.appendChild(card);

    // For toggling to add info
    const toggleDescriptionButton = card.querySelector(".toggle-info");
    const descriptionBox = card.querySelector(".question-info");

    toggleDescriptionButton.addEventListener('click', (e) => {
        descriptionBox.classList.toggle("is-visible");
        if (descriptionBox.classList.contains("is-visible")) {
            toggleDescriptionButton.textContent = "Hide info";
        } else{
            toggleDescriptionButton.textContent = "Add info";
        }

    })

    // Delete question
    const deleteBtn = card.querySelector('.delete-question');
    deleteBtn.addEventListener('click', (e) => {
        card.remove();
        updateQuestionNumbers();
        updateAllBranchDropdowns();
    });

    const addAnswerBtn = card.querySelector('.add-answer');
    const answersContainer = card.querySelector('.answers-container');

    // Always atleast 2 answers
    addAnswerRow(answersContainer);
    addAnswerRow(answersContainer);

    // For adding more answers
    addAnswerBtn.addEventListener('click', (e) => {
        addAnswerRow(answersContainer);
        updateDeleteButtons(answersContainer);
        updateAllBranchDropdowns();
    });

    updateQuestionNumbers();
    updateAllBranchDropdowns();
}

// For deleting a answer, only if there is more than 2
function updateDeleteButtons(answersContainer) {
    const rows = answersContainer.querySelectorAll('.answers-row');
    rows.forEach(((row, index) => {
        const btn = row.querySelector('.delete-answer');
        if (!btn) return;

        // Hide the delete button if there is 2 or less answers
        if (rows.length <=2 || index < 2) {
            btn.style.display = 'none';
        } else {
            btn.style.display = 'inline-block';
        }
    }));
}

function addAnswerRow(answersContainer) {
    // Allow answer to branch to another question
    const row = document.createElement("div");
    row.className = "answers-row";

    row.innerHTML = `
    <div class="answer-left">
    <input type="radio" disabled>
    <input type="text" class="answer-input" placeholder="Answer option">
    </div>
    <div>
    <span>Go to:</span>
    <select class="branch-select"></select>
    </div>
    <button type="button" class="delete-answer">X</button>
    `;

    answersContainer.appendChild(row);
    fillBranchOptions(row.querySelector(".branch-select"));

    const deleteBtn = row.querySelector('.delete-answer');
    deleteBtn.addEventListener('click', (e) => {
        const rows = answersContainer.querySelectorAll('.answers-row');
        if(rows.length > 2){
            row.remove();
            updateDeleteButtons(answersContainer);
            updateAllBranchDropdowns();
        }
    })
    updateDeleteButtons(answersContainer);
}

// Update question number
function updateQuestionNumbers() {
    const cards = [...questionContainer.querySelectorAll(".question-card")];

    cards.forEach((card, index) => {
        const number = index + 1;
        const numberSpan = card.querySelector(".question-number");
        numberSpan.textContent = number + ".";
    });
}

function getQuestionOptionList(){
    // Create list of questions for the dropdown
    const cards = [...questionContainer.querySelectorAll(".question-card")];

    return cards.map((card, index) => {
        const number = index + 1;
        const textInput = card.querySelector(".question-input");
        const title = textInput.value.trim() || "question";
        return {
            value: number.toString(),
            label: number + ". " + title
        };
    });
}

function fillBranchOptions(selectElement) {
    const previous = selectElement.value;
    const options = getQuestionOptionList();

    selectElement.innerHTML = "";

    // Default "next" option
    const NextOption = document.createElement("option");
    NextOption.value = "next";
    NextOption.textContent = "Next Question";
    selectElement.appendChild(NextOption);

    // One option per question
    options.forEach(option => {
        const o = document.createElement("option");
        o.value = option.value;
        o.textContent = option.label;
        selectElement.appendChild(o);
    });

    // End the form option
    const endOption = document.createElement("option");
    endOption.value = "end";
    endOption.textContent = "End of form";
    selectElement.appendChild(endOption);

    // End the form and tell client to refer to RCI
    const endReferOption = document.createElement("option");
    endReferOption.value = "end_refer";
    endReferOption.textContent = "End - Refer to RCI";
    selectElement.appendChild(endReferOption);

    if (previous) {
        const match = [...selectElement.options].find(o => o.value === previous);
        if (match) {
            selectElement.value = previous;
        }
    }
}

function updateAllBranchDropdowns() {
    // Refresh branch dropdowns
    const selects = questionContainer.querySelectorAll(".branch-select");
    selects.forEach((select) => fillBranchOptions(select));
}

// Update branching labels when question changes
questionContainer.addEventListener("input", event => {
    if (event.target.classList.contains("question-input")) {
        updateAllBranchDropdowns();
    }
});