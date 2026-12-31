import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { api } from '../api/client';
import ErrorAlert from '../components/ErrorAlert';
import { DecisionBadge, StatusBadge } from '../components/StatusBadge';
import { formatCurrency, humanize } from '../utils/format';

export default function ScoreDecisionPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const [applications, setApplications] = useState([]);
  const [app, setApp] = useState(null);
  const [rulesInfo, setRulesInfo] = useState(null);
  const [matrix, setMatrix] = useState([]);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const [allApps, rules, decisionMatrix] = await Promise.all([
          api.getApplications(),
          api.getScoringRules().catch(() => null),
          api.getDecisionMatrix().catch(() => [])
        ]);
        if (!active) return;
        setApplications(allApps);
        setRulesInfo(rules);
        setMatrix(decisionMatrix);

        if (id) {
          const found = await api.getApplicationById(id);
          if (active) setApp(found);
        } else if (allApps.length > 0) {
          setApp(allApps[0]);
        } else {
          setApp(null);
        }
      } catch (err) {
        if (active) setError(err);
      } finally {
        if (active) setLoading(false);
      }
    };
    load();
    return () => {
      active = false;
    };
  }, [id]);

  const circleVariant =
    app?.decisionCode === 'PLATINUM'
      ? 'platinum'
      : app?.decisionCode === 'GOLD'
        ? 'gold'
        : app?.decisionCode === 'VISA'
          ? 'visa'
          : app?.decisionCode === 'REQUEST_DOCUMENTS'
            ? 'docs'
            : 'manual';

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Credit Score &amp; Application Decision</h1>
          <p className="page-subtitle">
            Transparent breakdown of score source, overlapping rule priority, decision outcome, and credit limit.
          </p>
        </div>
        {applications.length > 0 && (
          <div className="field" style={{ minWidth: '260px' }}>
            <select
              aria-label="Select application"
              value={app?.id || ''}
              onChange={(e) => navigate(`/applications/${e.target.value}/decision`)}
            >
              {applications.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.applicationNumber} — {item.customerName} ({item.creditScore})
                </option>
              ))}
            </select>
          </div>
        )}
      </div>

      {location.state?.justSubmitted && (
        <div className="alert alert-success">
          Application submitted, scored, decided, and audited across all microservices.
        </div>
      )}

      <ErrorAlert error={error} onDismiss={() => setError(null)} />

      {loading ? (
        <div className="card">Loading score and decision details...</div>
      ) : !app ? (
        <div className="card">
          <div className="alert alert-info" style={{ marginBottom: 0 }}>
            No applications available yet. <Link to="/">Submit an application</Link> to view its credit score and decision breakdown.
          </div>
        </div>
      ) : (
        <>
          <div className="card">
            <div className="score-hero">
              <div>
                <div className={`score-circle ${circleVariant}`}>
                  <div className="score-number">{app.creditScore ?? '—'}</div>
                  <div className="score-caption">Credit Score</div>
                </div>
              </div>
              <div>
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', alignItems: 'center', marginBottom: '0.5rem' }}>
                  <StatusBadge status={app.status} />
                  <DecisionBadge code={app.decisionCode} label={app.decisionLabel} />
                  <span className="badge badge-neutral">{humanize(app.scoreSource)}</span>
                </div>
                <h2 style={{ margin: '0.25rem 0 0.5rem', fontSize: '1.5rem' }}>
                  {app.decisionLabel} — Credit Limit: {app.formattedCreditLimit}
                </h2>
                <p style={{ margin: '0 0 0.85rem', color: 'var(--ink-muted)' }}>{app.decisionReason}</p>
                <div className="grid-3" style={{ marginBottom: '1rem' }}>
                  <div>
                    <div className="kpi-label">Applicant</div>
                    <strong>{app.customerName}</strong>
                    <div style={{ fontSize: '0.78rem', color: 'var(--ink-subtle)' }}>{app.applicationNumber}</div>
                  </div>
                  <div>
                    <div className="kpi-label">Annual Salary</div>
                    <strong>{formatCurrency(app.annualSalary)}</strong>
                  </div>
                  <div>
                    <div className="kpi-label">Existing Cards</div>
                    <strong>{app.existingCreditCardCount}</strong>
                  </div>
                </div>
                <div style={{ display: 'flex', gap: '0.65rem', flexWrap: 'wrap' }}>
                  <Link to={`/applications/${app.id}/card-workflow`} className="btn btn-primary">
                    Open Demo Card Workflow →
                  </Link>
                  <Link to="/applications" className="btn btn-secondary">
                    View All Applications &amp; Audit
                  </Link>
                </div>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>Scoring Rule Evaluation Details</span>
              <span className="section-tag">Credit Rating Service</span>
            </div>
            <p style={{ marginTop: 0, color: 'var(--ink-muted)', fontSize: '0.92rem' }}>
              <strong>Explanation:</strong> {app.scoreExplanation || '—'}
            </p>
            <div className="grid-2">
              <div>
                <div className="kpi-label" style={{ marginBottom: '0.4rem' }}>Winning Rule Applied</div>
                <span className="badge badge-info">{app.appliedRule}</span>
              </div>
              <div>
                <div className="kpi-label" style={{ marginBottom: '0.4rem' }}>All Matched Rules</div>
                <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                  {(app.matchedRules || []).map((rule) => (
                    <span key={rule} className={`badge ${rule === app.appliedRule ? 'badge-approved' : 'badge-neutral'}`}>
                      {rule}
                    </span>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </>
      )}

      <div className="grid-2">
        <div className="card">
          <div className="card-title">
            <span>Hackathon Scoring Rule Priority</span>
            <span className="section-tag">Overlap Policy</span>
          </div>
          <p style={{ fontSize: '0.84rem', color: 'var(--ink-muted)', marginTop: 0 }}>
            {rulesInfo?.policy || 'Existing bureau score is checked first; otherwise rules are evaluated strictly in priority order.'}
          </p>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Priority</th>
                  <th>Rule</th>
                  <th>Score</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td><strong>0</strong></td>
                  <td>Existing Bureau Credit Score</td>
                  <td><strong>Bureau Value</strong></td>
                </tr>
                {(rulesInfo?.fallbackRules || []).map((rule) => (
                  <tr key={rule.code} className={app?.appliedRule === rule.code ? 'highlight-row' : ''}>
                    <td><strong>{rule.priority}</strong></td>
                    <td>{rule.description}</td>
                    <td><strong>{rule.score}</strong></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="card">
          <div className="card-title">
            <span>Decision Matrix</span>
            <span className="section-tag">Decision Service</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Score</th>
                  <th>Decision</th>
                  <th>Credit Limit</th>
                </tr>
              </thead>
              <tbody>
                {matrix.map((row) => (
                  <tr key={row.score} className={app?.creditScore === row.score ? 'highlight-row' : ''}>
                    <td><strong>{row.score}</strong></td>
                    <td>{row.decisionLabel}</td>
                    <td><strong>{row.creditLimit}</strong></td>
                  </tr>
                ))}
                <tr className={app?.decisionCode === 'MANUAL_REVIEW' ? 'highlight-row' : ''}>
                  <td><strong>Other</strong></td>
                  <td>Manual review required (unexpected score)</td>
                  <td><strong>N/A</strong></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
