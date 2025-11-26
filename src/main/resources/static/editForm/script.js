class QuestionnaireBuilder {
    constructor() {
        // Main container and add quesiton button
        this.questionContainer = document.getElementById('question-container');
        this.addQuestionButton = document.getElementById('add-question');
        this.startStatementInput = document.getElementById('openingStatement');
        this.saveFormButton = document.getElementById('save-form');

        // Load questionnaire data
        this.categoryDropdown = document.querySelector('.category-dropdown');
        this.formTitleInput = document.querySelector('.form-title-input');

        // Start everything
        this.init();
    }

    init() {
        // Add question when the button is clicked
        this.addQuestionButton.addEventListener('click', (e) => {
            this.addQuestion();
            this.updateAllBranchDropdowns();
        });

        // Let the info box auto expand as the user types
        document.addEventListener('input', (e) => {
            if (e.target.classList.contains("question-info")) {
                e.target.style.height = "auto";
                e.target.style.height = (e.target.scrollHeight) + "px";
            }
        });

        // Update branching labels when question changes
        this.questionContainer.addEventListener("input", event => {
            if (event.target.classList.contains("question-input")) {
                this.updateAllBranchDropdowns();
            }
        });

        // When a category is picked from the dropdown, load the questions
        this.categoryDropdown.addEventListener('change', (e) => {
            const categoryName = e.target.value;
            this.loadQuestionnaire(categoryName);
        });

        // Start with atleast one question
        if (this.categoryDropdown.value) {
            this.loadQuestionnaire(this.categoryDropdown.value);
        } else {
            this.addQuestion();
        }

        // Track when the save form button is clicked
        this.saveFormButton.addEventListener('click', (e) => {
            this.saveQuestionnaire();
        })
    }

    // Making sure there is atleast 2 answers
    ensureMinimumAnswers(answersContainer, min = 2) {
        const current = answersContainer.querySelectorAll(".answers-row").length;
        for (let i = current; i < min; i++) {
            this.addAnswerRow(answersContainer);
        }
    }

    // Creating the question questionCard
    addQuestion(questionData = {}) {
        // Make the new question questionCard
        const questionCard = this.createQuestionCard(questionData);
        this.questionContainer.appendChild(questionCard);

        const answersContainer = questionCard.querySelector('.answers-container');
        const addAnswerButton = questionCard.querySelector('.add-answer');

        // Always atleast 2 answers
        this.ensureMinimumAnswers(answersContainer);

        // For adding more answers
        addAnswerButton.addEventListener('click', () => {
            this.addAnswerRow(answersContainer);
            this.updateDeleteButtons(answersContainer);
            this.updateAllBranchDropdowns();
        });

        // Keep question number and dropdowns up to date
        this.updateQuestionNumbers();
        this.updateAllBranchDropdowns();
    }

    createQuestionCard(questionData = {}) {
        // Work out the question number
        const questionNumber = this.questionContainer.children.length + 1;

        const questionCard = document.createElement("div");
        questionCard.className = "question-card";
        questionCard.dataset.questionID = questionNumber;
        questionCard.innerHTML =`
            <div class="question-header">
                <span class="question-number">${questionNumber}.</span>
                <input
                    type="text"
                    class="question-input"
                    value="${questionData.questionText || ''}"
                    placeholder="Enter question"
                >
                <button type="button" class="delete-question">X</button>  
            </div>
            <div class="info-row">
                <button type="button" class="toggle-info">Add info</button>
                <textarea class="question-info" placeholder="Enter info (optional)">${questionData.questionInfo || ""}</textarea>
            </div>
            <div class="answers-container"></div>
            <button type="button" class="add-answer">Add Answer</button>
        `;

        // For toggling to add info
        const toggleDescriptionButton = questionCard.querySelector(".toggle-info");
        const descriptionBox = questionCard.querySelector(".question-info");

        toggleDescriptionButton.addEventListener('click', () => {
            descriptionBox.classList.toggle("is-visible");
            if (descriptionBox.classList.contains("is-visible")) {
                toggleDescriptionButton.textContent = "Hide info";
            } else{
                toggleDescriptionButton.textContent = "Add info";
            }
        });

        // Delete question
        const deleteBtn = questionCard.querySelector('.delete-question');
        deleteBtn.addEventListener('click', () => {
            questionCard.remove();
            //After deleting, update numbers and dropdowns
            this.updateQuestionNumbers();
            this.updateAllBranchDropdowns();
        });

        return questionCard;
    }

    // For deleting a answer, only if there is more than 2
    updateDeleteButtons(answersContainer) {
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

    addAnswerRow(answersContainer, answerData = {}) {
        // Allow answers to take the user to another question
        const row = document.createElement("div");
        row.className = "answers-row";

        // Inject answerData.answerText
        row.innerHTML = `
            <div class="answer-left">
                <input type="radio" disabled>
                <input type="text" class="answer-input" value="${answerData.answerText || ''}" placeholder="Answer option">
            </div>
            <div>
                <span>Go to:</span>
                <select class="branch-select"></select>
            </div>
            <button type="button" class="delete-answer">X</button>
        `;

        // Add the row into this question
        answersContainer.appendChild(row);
        const select = row.querySelector(".branch-select");

        if (answerData.nextQuestionId) {
            select.dataset.nextId = answerData.nextQuestionId;
        }
        if (answerData.outcomeCode) {
            select.dataset.outcome = answerData.outcomeCode;
        }

        // Fill the dropdown options
        this.fillBranchOptions(select);

        const deleteBtn = row.querySelector('.delete-answer');
        deleteBtn.addEventListener('click', () => {
            const rows = answersContainer.querySelectorAll('.answers-row');
            if(rows.length > 2){
                row.remove();
                this.updateDeleteButtons(answersContainer);
                this.updateAllBranchDropdowns();
            }
        });

        // Show or hide the delete button
        this.updateDeleteButtons(answersContainer);
    }

    // Update question number
    updateQuestionNumbers() {
        const cards = [...this.questionContainer.querySelectorAll(".question-card")];

        cards.forEach((questionCard, index) => {
            const number = index + 1;
            const numberSpan = questionCard.querySelector(".question-number");
            numberSpan.textContent = number + ".";
        });
    }

    getQuestionOptionList(){
        // Create list of questions for the dropdown
        const cards = [...this.questionContainer.querySelectorAll(".question-card")];

        return cards.map((questionCard, index) => {
            const number = index + 1;
            const textInput = questionCard.querySelector(".question-input");
            const title = textInput.value.trim() || "question";
            return {
                value: number.toString(),
                label: number + ". " + title
            };
        });
    }

    fillBranchOptions(selectElement) {
        const previous = selectElement.value;
        const options = this.getQuestionOptionList();

        selectElement.innerHTML = "";

        // Default "next" option
        const nextQuestionOption = document.createElement("option");
        nextQuestionOption.value = "next";
        nextQuestionOption.textContent = "Next Question";
        selectElement.appendChild(nextQuestionOption);

        // One option per question
        options.forEach(option => {
            const optionElement  = document.createElement("option");
            optionElement .value = option.value;
            optionElement .textContent = option.label;
            selectElement.appendChild(optionElement);
        });

        // End the form option
        const endOption = document.createElement("option");
        endOption.value = "END";
        endOption.textContent = "End form";
        selectElement.appendChild(endOption);

        // End the form and tell client to refer to RCI
        const endReferOption = document.createElement("option");
        endReferOption.value = "RCI";
        endReferOption.textContent = "End - Refer to RCI";
        selectElement.appendChild(endReferOption);

        if (previous) {
            const match = [...selectElement.options].find(o => o.value === previous);
            if (match) {
                selectElement.value = previous;
            }
        }
    }

    updateAllBranchDropdowns() {
        // Refresh branch dropdowns
        const selects = this.questionContainer.querySelectorAll(".branch-select");
        selects.forEach((select) => this.fillBranchOptions(select));
    }

    // Fetch the data
    loadQuestionnaire(categoryName) {
        fetch(`/api/questionnaire/${categoryName}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error("Questionnaire not found");
                }
                return response.json();
            })
            .then(data => {
                this.populateForm(data);
            })
            .catch(err => {
                console.warn("No data found for this category, starting fresh.", err);
                this.questionContainer.innerHTML = '';
                this.addQuestion();
            });
    }

    // Fill the form with the data
    populateForm(data) {
        // Set the title and starting statements
        this.formTitleInput.value = data.name || "Untitled Quiz";
        this.startStatementInput.value = data.startStatement || "";
        // Remove old questions
        this.questionContainer.innerHTML = '';

        // Change question IDs to numbers
        const idToNumMap = {};
        if (data.questions) {
            data.questions.forEach((q, index) => {
                // Map UUID to "1", "2", "3"...
                idToNumMap[q.id] = (index + 1).toString();
            });
        }

        //Add each question
        if (data.questions && data.questions.length > 0) {
            data.questions.forEach((questionData) => {
                this.addQuestionWithData(questionData);
            });
        } else {
            this.addQuestion();
        }

        // Update the dropdown for where the answer leads
        this.updateAllBranchDropdowns();

        const allSelects = this.questionContainer.querySelectorAll(".branch-select");
        allSelects.forEach(select => {
            const nextId = select.dataset.nextId;
            const outcome = select.dataset.outcome;

            // Set the value based on outcome or nextId
            if (outcome) {
                select.value = outcome;
            } else if (nextId && idToNumMap[nextId]) {
                select.value = idToNumMap[nextId];
            } else {
                // Default fallback
                select.value = "next";
            }
        });
    }

    // Add a question questionCard with the data
    addQuestionWithData(data) {
        // Make the new question questionCard with data
        const questionCard = this.createQuestionCard(data);
        this.questionContainer.appendChild(questionCard);

        // Handle Answers
        const answersContainer = questionCard.querySelector('.answers-container');
        const addAnswerButton = questionCard.querySelector('.add-answer');

        // Loop through the answers in the JSON
        if (data.answers && data.answers.length > 0) {
            data.answers.forEach(ans => {
                this.addAnswerRow(answersContainer, ans);
            });
        } else {
            // Fallback if no answers are in the db
            this.ensureMinimumAnswers(answersContainer);
        }

        // Add new answers when button clicked
        addAnswerButton.addEventListener('click', () => {
            this.addAnswerRow(answersContainer);
            this.updateDeleteButtons(answersContainer);
            this.updateAllBranchDropdowns();
        });
        this.updateQuestionNumbers();
        this.updateAllBranchDropdowns();
    }

    saveQuestionnaire() {
        //Build teh questionnaire object
        const questionnaireDTO = {
            name: this.formTitleInput.value,
            categoryName: this.categoryDropdown.value,
            startStatement: this.startStatementInput.value,
            questions: []
        };

        // Loop through each question
        const questionCards = this.questionContainer.querySelectorAll('.question-card');
        questionCards.forEach((card) => {
            const qDto = {
                id: card.dataset.serverUuid || null,
                questionText: card.querySelector('.question-input').value,
                questionInfo: card.querySelector('.question-info').value,
                answers: []
            };

            // Loop through each answer
            const answerRows = card.querySelectorAll('.answers-row');
            answerRows.forEach((row) => {
                const select = row.querySelector(".branch-select");
                const answerDto = {
                    id: row.dataset.serverUuid || null,
                    answerText: row.querySelector('.answer-input').value,
                    nextQuestionRef: select.value
                };
                qDto.answers.push(answerDto);
            });

            // Add question to the list
            questionnaireDTO.questions.push(qDto);
        });

        // Send the questionnaire to the server
        fetch('/api/questionnaire/save', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                // Add CSRF token
                'X-CSRF-TOKEN': document.cookie.replace(/(?:(?:^|.*;\s*)XSRF-TOKEN\s*\=\s*([^;]*).*$)|^.*$/, '$1')
            },
            body: JSON.stringify(questionnaireDTO)
        })
            .then(response => {
                if(response.ok) {
                    alert("Questionnaire saved successfully!");
                    // Reload so new UUIDs
                    this.loadQuestionnaire(this.categoryDropdown.value);
                } else {
                    alert("Error saving questionnaire.");
                }
            })
            .catch(error => console.error('Error:', error));
    }
}

// Run the builder when the page loads
new QuestionnaireBuilder();
