import React from 'react';
import { formatDateTime, humanize } from '../utils/format';

export default function AuditTimeline({ events }) {
  if (!events || events.length === 0) {
    return <p style={{ color: 'var(--ink-subtle)', fontSize: '0.88rem', margin: 0 }}>No audit events recorded yet.</p>;
  }

  return (
    <div className="audit-timeline">
      {events.map((evt) => (
        <div key={evt.eventId || evt.id} className="audit-item">
          <div className="audit-item-header">
            <span>
              {humanize(evt.eventType)} <span className="badge badge-neutral" style={{ marginLeft: '0.35rem' }}>{evt.serviceName}</span>
            </span>
            <span style={{ color: 'var(--ink-subtle)', fontWeight: 500 }}>{formatDateTime(evt.occurredAt)}</span>
          </div>
          <div className="audit-item-summary">{evt.summary}</div>
          <div style={{ fontSize: '0.74rem', color: 'var(--ink-subtle)', marginTop: '0.15rem' }}>
            Event ID: {evt.eventId} · Actor: {evt.actor}
          </div>
        </div>
      ))}
    </div>
  );
}
