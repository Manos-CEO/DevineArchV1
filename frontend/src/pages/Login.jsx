import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import IconArtwork from "../components/IconArtwork";
import ThemeToggle from "../components/ThemeToggle";
import { useAuth } from "../contexts/AuthContext";

const highlights = [
  "Embossed dashboards for wardens and clergy",
  "Song planning, choir reminders, and reports",
  "Day and night liturgical viewing modes",
];

function StatusPill({ children }) {
  return <span className="login-pill">{children}</span>;
}

export default function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();
  const [workspace, setWorkspace] = useState("main");
  const [identifier, setIdentifier] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const destination = location.state?.from?.pathname || "/dashboard";

  const handleSubmit = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError("");

    const result = await login(workspace, identifier, password);
    if (result.success) {
      navigate(destination, { replace: true });
    } else {
      setError(result.message);
    }

    setSubmitting(false);
  };

  return (
    <div className="login-screen">
      <div className="login-screen__toggle">
        <ThemeToggle />
      </div>
      <section className="login-hero skeuo-card">
        <div className="login-hero__art">
          <IconArtwork name="cross" size={108} title="Church cross" />
          <IconArtwork name="service-schedule" size={86} title="Service schedule" />
          <IconArtwork name="music-note" size={82} title="Music note" />
        </div>
        <div className="login-hero__copy">
          <span className="eyebrow">Skeuomorphic sanctuary UI</span>
          <h1>Church DevineArch</h1>
          <p>
            A tactile parish workspace shaped like embossed paper, recessed ledgers, and pressable
            brass controls instead of flat admin chrome.
          </p>
          <div className="stack-list">
            {highlights.map((highlight) => (
              <div key={highlight} className="inset-panel compact-row">
                <StatusPill>{highlight}</StatusPill>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="login-card skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Sign in</span>
            <h2>Enter the parish office</h2>
          </div>
          <IconArtwork name="praying-hands" size={52} title="Prayer" />
        </div>

        {error ? <div className="inline-alert inset-panel">{error}</div> : null}

        <form className="form-grid" onSubmit={handleSubmit}>
          <label>
            <span className="ui-label">Workspace</span>
            <input className="input" value={workspace} onChange={(event) => setWorkspace(event.target.value)} />
          </label>
          <label>
            <span className="ui-label">Email or username</span>
            <input
              className="input"
              value={identifier}
              onChange={(event) => setIdentifier(event.target.value)}
              placeholder="Enter workspace username or email"
            />
          </label>
          <label>
            <span className="ui-label">Password</span>
            <input
              className="input"
              type="password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Enter your password"
            />
          </label>
          <button type="submit" className="button button--primary login-submit" disabled={submitting}>
            {submitting ? "Opening…" : "Enter workspace"}
          </button>
        </form>
      </section>
    </div>
  );
}
