import React from 'react';
import { humanize } from '../utils/format';

export function StatusBadge({ status }) {
  const cls =
    status === 'APPROVED'
      ? 'badge-approved'
      : status === 'DOCUMENTS_REQUIRED'
        ? 'badge-warning'
        : status === 'MANUAL_REVIEW'
          ? 'badge-info'
          : status === 'DECLINED'
            ? 'badge-danger'
            : 'badge-neutral';
  return <span className={`badge ${cls}`}>{humanize(status)}</span>;
}

export function DecisionBadge({ code, label }) {
  const cls =
    code === 'PLATINUM'
      ? 'badge-platinum'
      : code === 'GOLD'
        ? 'badge-gold'
        : code === 'VISA'
          ? 'badge-visa'
          : code === 'REQUEST_DOCUMENTS'
            ? 'badge-warning'
            : code === 'MANUAL_REVIEW'
              ? 'badge-info'
              : 'badge-neutral';
  return <span className={`badge ${cls}`}>{label || humanize(code)}</span>;
}
