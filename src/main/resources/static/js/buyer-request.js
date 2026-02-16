// AJAX Buyer Request Submission - No Page Reload

function submitBuyerRequest(realtyId, requestType, propertyTitle) {
    const comments = document.getElementById('requestComments')?.value || '';
    
    // Show loading state
    const submitBtn = event.target;
    const originalText = submitBtn.innerHTML;
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Sending...';
    
    const formData = new FormData();
    formData.append('realtyId', realtyId);
    formData.append('requestType', requestType);
    formData.append('comments', comments);
    
    fetch('/api/buyer/request', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showSuccessMessage(`Request for "${propertyTitle}" submitted successfully!`);
            
            // Close modal if open
            const modal = bootstrap.Modal.getInstance(document.getElementById('requestModal'));
            if (modal) {
                modal.hide();
            }
            
            // Reset form
            if (document.getElementById('requestComments')) {
                document.getElementById('requestComments').value = '';
            }
            
            // Reload dashboard after short delay
            setTimeout(() => {
                window.location.href = '/buyer/dashboard';
            }, 1500);
        } else {
            showErrorMessage(data.message || 'Failed to submit request');
            submitBtn.disabled = false;
            submitBtn.innerHTML = originalText;
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showErrorMessage('Network error. Please try again.');
        submitBtn.disabled = false;
        submitBtn.innerHTML = originalText;
    });
}

function showSuccessMessage(message) {
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-success alert-dismissible fade show position-fixed top-0 start-50 translate-middle-x mt-3';
    alertDiv.style.zIndex = '9999';
    alertDiv.style.minWidth = '400px';
    alertDiv.innerHTML = `
        <strong>Success!</strong> ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    document.body.appendChild(alertDiv);
    
    setTimeout(() => {
        alertDiv.remove();
    }, 3000);
}

function showErrorMessage(message) {
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-danger alert-dismissible fade show position-fixed top-0 start-50 translate-middle-x mt-3';
    alertDiv.style.zIndex = '9999';
    alertDiv.style.minWidth = '400px';
    alertDiv.innerHTML = `
        <strong>Error!</strong> ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    document.body.appendChild(alertDiv);
    
    setTimeout(() => {
        alertDiv.remove();
    }, 3000);
}
