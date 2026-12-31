import React from 'react';

export default function ErrorAlert({ error, onDismiss }) {
  if (!error) return null;
  const fieldEntries = error.fieldErrors ? Object.entries(error.fieldErrors) : [];

  return (
    <div className="alert alert-error" role="alert">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '1rem' }}>
        <div>
          <strong>{error.status ? `Error ${error.status}: ` : ''}{error.message || String(error)}</strong>
          {fieldEntries.length > 0 && (
            <ul style={{ margin: '0.5rem 0 0', paddingLeft: '1.25rem' }}>
              {fieldEntries.map(([field, msg]) => (
                <li key={field}>
                  <strong>{field}:</strong> {msg}
                </li>
              ))}
            </ul>
          )}
        </div>
        {onDismiss && (
          <button type="button" className="btn btn-secondary btn-sm" onClick={onDismiss}>
            Dismiss
          </button>
        )}
      </div>
    </div>
  );
}
