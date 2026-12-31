import React, { useEffect, useState } from 'react';
import { Link, NavLink } from 'react-router-dom';
import { api } from '../api/client';

export default function Navbar() {
  const [health, setHealth] = useState({ overallStatus: 'CHECKING' });

  useEffect(() => {
    let active = true;
    const check = async () => {
      try {
        const res = await api.getGatewayHealth();
        if (active) setHealth(res);
      } catch {
        if (active) setHealth({ overallStatus: 'DOWN' });
      }
    };
    check();
    const timer = setInterval(check, 20000);
    return () => {
      active = false;
      clearInterval(timer);
    };
  }, []);

  const dotClass =
    health.overallStatus === 'UP'
      ? 'health-dot'
      : health.overallStatus === 'DEGRADED'
        ? 'health-dot degraded'
        : 'health-dot down';

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand">
          <div className="brand-mark">AB</div>
          <div>
            <div className="brand-title">AuraBank CardFlow</div>
            <div className="brand-sub">Hackathon Credit Card Portal</div>
          </div>
        </Link>

        <nav className="nav-links" aria-label="Main navigation">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Apply Now
          </NavLink>
          <NavLink to="/applications" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Application Status
          </NavLink>
          <NavLink to="/decision" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Score &amp; Decision
          </NavLink>
          <NavLink to="/card-workflow" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Card &amp; PIN Workflow
          </NavLink>
        </nav>

        <div className="health-pill" title="API Gateway & Microservices status">
          <span className={dotClass} />
          Gateway: {health.overallStatus}
        </div>
      </div>
    </header>
  );
}
