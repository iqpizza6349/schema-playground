// Common utility functions for Schema Playground

// Show loading spinner
function showLoading(elementId) {
  const element = document.getElementById(elementId);
  if (element) {
    element.innerHTML = '<div class="text-center"><div class="spinner-border" role="status"></div></div>';
  }
}

// Hide loading spinner
function hideLoading(elementId) {
  const element = document.getElementById(elementId);
  if (element) {
    element.innerHTML = '';
  }
}

// Show error message
function showError(message) {
  alert(message);
}

// Show success message
function showSuccess(message) {
  alert(message);
}

// Format SQL
function formatSQL(sql) {
  return sql.trim();
}

// Handle fetch errors
function handleFetchError(error) {
  console.error('Fetch error:', error);
  showError('An error occurred. Please try again.');
}

// Confirm action
function confirmAction(message) {
  return confirm(message);
}

console.log('Schema Playground initialized');
