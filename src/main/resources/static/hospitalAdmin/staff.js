function openEditModal(button) {
    // Get data from  the button
    const staffId = button.getAttribute('data-id');
    const staffFirstName = button.getAttribute('data-firstname');
    const staffLastName = button.getAttribute('data-lastname');
    const staffEmail = button.getAttribute('data-email');

    // Populate the inputs
    document.getElementById('edit-id').value = staffId;
    document.getElementById('edit-firstName').value = staffFirstName;
    document.getElementById('edit-lastName').value = staffLastName;
    document.getElementById('edit-email').value = staffEmail;

    // Show modal
    document.getElementById('editModal').style.display = 'flex';
}

function closeEditModal() {
    document.getElementById('editModal').style.display = 'none';
}