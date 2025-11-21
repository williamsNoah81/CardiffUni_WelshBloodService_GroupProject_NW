// Main container and add quesiton button
const questionContainer = document.getElementById('question-container');
const addQuestionBtn = document.getElementById('add-question');

// Add question when the button is clicked
addQuestionBtn.addEventListener('click', (e) => {
    addQuestion();
    updateAllBranchDropdowns();
});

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
            </div>
    <div class="answers-container"></div>
    <button type="button" class="add-answer-btn">Add Answer</button>
    `;

    questionContainer.appendChild(card);

    const addAnswerBtn = card.querySelector('.add-answer-btn');
    const answersContainer = card.querySelector('.answers-container');

    // Always atleast 2 answers
    addAnswerRow(answersContainer);
    addAnswerRow(answersContainer);

    // For adding more answers
    addAnswerBtn.addEventListener('click', (e) => {
    addAnswerRow(answersContainer);
    updateAllBranchDropdowns();
    });

    updateQuestionNumbers();
    updateAllBranchDropdowns();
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
    <div class="branching-logic">
    <span>Go to:</span>
    <select class="branch-select"></select>
    </div>
    `;

    answersContainer.appendChild(row);
    fillBranchOptions(row.querySelector(".branch-select"));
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

    // Enf of form option
    const endOption = document.createElement("option");
    endOption.value = "end";
    endOption.textContent = "End of form";
    selectElement.appendChild(endOption);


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