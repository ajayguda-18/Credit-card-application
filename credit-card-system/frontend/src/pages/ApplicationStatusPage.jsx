import React, { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import AuditTimeline from '../components/AuditTimeline';
import ErrorAlert from '../components/ErrorAlert';
import { DecisionBadge, StatusBadge } from '../components/StatusBadge';
import { formatCurrency, formatDateTime, humanize } from '../utils/format';

export default function ApplicationStatusPage() {
  const [applications, setApplications] = useState([]);
  const [summary, setSummary] = useState(null);
  const [statusFilter, setStatusFilter] = useState('');
  const [search, setSearch] = useState('');
  const [selectedId, setSelectedId] = useState(null);
  const [auditEvents, setAuditEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [overrideCode, setOverrideCode] = useState('GOLD');
  const [overrideReason, setOverrideReason] = useState('');
  const [overrideBusy, setOverrideBusy] = useState(false);

  const loadData = async (filter = statusFilter) => {
    setLoading(true);
    setError(null);
    try {
      const [apps, sum] = await Promise.all([
        api.getApplications(filter),
        api.getApplicationSummary()
      ]);
      setApplications(apps);
      setSummary(sum);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData(statusFilter);
  }, [statusFilter]);

  const selectApplication = async (id) => {
    if (selectedId === id) {
      setSelectedId(null);
      setAuditEvents([]);
      return;
    }
    setSelectedId(id);
    try {
      const events = await api.getApplicationAudit(id);
      setAuditEvents(events);
    } catch {
      setAuditEvents([]);
    }
  };

  const handleDecisionOverride = async (e) => {
    e.preventDefault();
    if (!selectedId || !overrideReason.trim()) return;
    setOverrideBusy(true);
    setError(null);
    try {
      await api.updateDecision(selectedId, {
        decisionCode: overrideCode,
        reason: overrideReason.trim(),
        reviewer: 'DEMO_UNDERWRITER'
      });
      setOverrideReason('');
      await loadData(statusFilter);
      const events = await api.getApplicationAudit(selectedId);
      setAuditEvents(events);
    } catch (err) {
      setError(err);
    } finally {
      setOverrideBusy(false);
    }
  };

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return applications;
    return applications.filter(
      (a) =>
        a.customerName?.toLowerCase().includes(q) ||
        a.applicationNumber?.toLowerCase().includes(q) ||
        a.identityDocumentNumber?.toLowerCase().includes(q)
    );
  }, [applications, search]);

  const selectedApp = applications.find((a) => a.id === selectedId);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Application Status &amp; Audit History</h1>
          <p className="page-subtitle">
            Track submitted applications, inspect immutable audit trails, and simulate underwriting decision updates.
          </p>
        </div>
        <Link to="/" className="btn btn-primary">+ New Application</Link>
      </div>

      <ErrorAlert error={error} onDismiss={() => setError(null)} />

      {summary && (
        <div className="grid-4" style={{ marginBottom: '1.25rem' }}>
          <div className="kpi-card">
            <div className="kpi-label">Total Applications</div>
            <div className="kpi-value">{summary.totalApplications ?? 0}</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Approved</div>
            <div className="kpi-value" style={{ color: 'var(--success)' }}>
              {summary.byStatus?.APPROVED ?? 0}
            </div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Docs / Manual Review</div>
            <div className="kpi-value" style={{ color: 'var(--warning)' }}>
              {(summary.byStatus?.DOCUMENTS_REQUIRED ?? 0) + (summary.byStatus?.MANUAL_REVIEW ?? 0)}
            </div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Total Credit Extended</div>
            <div className="kpi-value" style={{ color: 'var(--primary)' }}>
              {formatCurrency(summary.totalCreditExtended ?? 0)}
            </div>
          </div>
        </div>
      )}

      <div className="card">
        <div className="grid-2" style={{ marginBottom: '1rem' }}>
          <div className="field">
            <label htmlFor="searchBox">Search by applicant, app number, or document ID</label>
            <input
              id="searchBox"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="e.g. Maya Lin or APP-..."
            />
          </div>
          <div className="field">
            <label htmlFor="statusFilter">Filter by status</label>
            <select id="statusFilter" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="">All statuses</option>
              <option value="APPROVED">Approved</option>
              <option value="DOCUMENTS_REQUIRED">Documents Required</option>
              <option value="MANUAL_REVIEW">Manual Review</option>
              <option value="DECLINED">Declined</option>
            </select>
          </div>
        </div>

        {loading ? (
          <p style={{ color: 'var(--ink-subtle)' }}>Loading applications...</p>
        ) : filtered.length === 0 ? (
          <div className="alert alert-info" style={{ marginBottom: 0 }}>
            No applications found. <Link to="/">Submit your first credit card application</Link> to see it here.
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Application</th>
                  <th>Applicant</th>
                  <th>Score</th>
                  <th>Decision</th>
                  <th>Credit Limit</th>
                  <th>Status</th>
                  <th>Card Stage</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((app) => (
                  <tr key={app.id} className={selectedId === app.id ? 'highlight-row' : ''}>
                    <td>
                      <strong>{app.applicationNumber}</strong>
                      <div style={{ fontSize: '0.75rem', color: 'var(--ink-subtle)' }}>
                        {formatDateTime(app.createdAt)}
                      </div>
                    </td>
                    <td>
                      {app.customerName}
                      <div style={{ fontSize: '0.75rem', color: 'var(--ink-subtle)' }}>
                        {formatCurrency(app.annualSalary)} · {app.existingCreditCardCount} cards
                      </div>
                    </td>
                    <td>
                      <strong>{app.creditScore ?? '—'}</strong>
                      <div style={{ fontSize: '0.72rem', color: 'var(--ink-subtle)' }}>
                        {humanize(app.scoreSource)}
                      </div>
                    </td>
                    <td><DecisionBadge code={app.decisionCode} label={app.decisionLabel} /></td>
                    <td><strong>{app.formattedCreditLimit}</strong></td>
                    <td><StatusBadge status={app.status} /></td>
                    <td style={{ fontSize: '0.8rem', color: 'var(--ink-muted)' }}>{humanize(app.cardWorkflowStage)}</td>
                    <td>
                      <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => selectApplication(app.id)}
                        >
                          {selectedId === app.id ? 'Hide Audit' : 'Audit Trail'}
                        </button>
                        <Link to={`/applications/${app.id}/decision`} className="btn btn-secondary btn-sm">
                          Score
                        </Link>
                        <Link to={`/applications/${app.id}/card-workflow`} className="btn btn-primary btn-sm">
                          Card Flow
                        </Link>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selectedApp && (
        <div className="grid-2">
          <div className="card">
            <div className="card-title">
              <span>Audit History — {selectedApp.applicationNumber}</span>
              <span className="section-tag">Audit Service</span>
            </div>
            <AuditTimeline events={auditEvents} />
          </div>

          <div className="card">
            <div className="card-title">
              <span>Underwriter Decision Override (Demo)</span>
              <span className="section-tag">Logs DECISION_CHANGED</span>
            </div>
            <p style={{ fontSize: '0.86rem', color: 'var(--ink-muted)', marginTop: 0 }}>
              Demonstrates recording a <code>DECISION_CHANGED</code> audit event when an underwriter updates an application outcome (e.g., after receiving additional documents or completing manual review).
            </p>
            <form onSubmit={handleDecisionOverride} style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              <div className="field">
                <label htmlFor="overrideCode">New Decision Tier</label>
                <select id="overrideCode" value={overrideCode} onChange={(e) => setOverrideCode(e.target.value)}>
                  <option value="PLATINUM">Platinum ($40,000)</option>
                  <option value="GOLD">Gold ($20,000)</option>
                  <option value="VISA">Visa ($10,000)</option>
                  <option value="REQUEST_DOCUMENTS">Request additional documents (N/A)</option>
                  <option value="MANUAL_REVIEW">Manual review required (N/A)</option>
                  <option value="DECLINED">Declined (N/A)</option>
                </select>
              </div>
              <div className="field">
                <label htmlFor="overrideReason">Reason for Change <span className="required-star">*</span></label>
                <input
                  id="overrideReason"
                  value={overrideReason}
                  onChange={(e) => setOverrideReason(e.target.value)}
                  placeholder="e.g. Verified income documents submitted"
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary" disabled={overrideBusy || !overrideReason.trim()}>
                {overrideBusy ? 'Updating Decision...' : 'Update Decision & Record Audit'}
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
