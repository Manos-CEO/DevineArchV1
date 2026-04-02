import { useEffect, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import IconArtwork from "../components/IconArtwork";
import api from "../api/axios";

export default function Reports() {
  const [overview, setOverview] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchReports = async () => {
      try {
        const response = await api.get("/reports/overview");
        setOverview(response.data);
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Reports could not be loaded.");
      }
    };

    fetchReports();
  }, []);

  const insights = overview?.insights || [];
  const attendance = overview?.attendance || [];
  const participation = overview?.participation || [];
  const finance = overview?.finance || [];

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Reports</span>
          <h2>Leadership-ready attendance, participation, and finance snapshots.</h2>
          <p>The reporting layer now renders directly from backend aggregates instead of local chart fixtures.</p>
        </div>
        <div className="button-row">
          <div className="inset-panel compact-row">Real attendance trend</div>
          <div className="inset-panel compact-row">Real participation summary</div>
          <div className="inset-panel compact-row">Real finance variance</div>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="metric-grid metric-grid--compact">
        {insights.length ? (
          insights.map((insight) => (
            <article key={insight.title} className="skeuo-card">
              <span className="ui-label">{insight.title}</span>
              <strong className="metric-value">{insight.value}</strong>
              <p>{insight.detail}</p>
            </article>
          ))
        ) : (
          <article className="skeuo-card">
            <span className="ui-label">No report data</span>
            <strong className="metric-value">0</strong>
            <p>Report insights will appear once attendance and finance records are stored.</p>
          </article>
        )}
      </section>

      <section className="analytics-grid">
        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Attendance trend</span>
              <h2>Weekly service movement</h2>
            </div>
            <IconArtwork name="service-schedule" size={42} title="Attendance trend" />
          </div>
          <div className="chart-shell">
            <ResponsiveContainer width="100%" height={280}>
              <LineChart data={attendance}>
                <CartesianGrid stroke="rgba(112,138,131,0.16)" vertical={false} />
                <XAxis dataKey="period" tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} />
                <YAxis tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} />
                <Tooltip
                  contentStyle={{
                    background: "var(--card-bg)",
                    borderRadius: 16,
                    border: "1px solid var(--border-light)",
                    boxShadow: "6px 6px 16px var(--shadow)",
                  }}
                />
                <Line type="monotone" dataKey="attendance" stroke="var(--primary)" strokeWidth={4} dot={{ r: 4 }} />
                <Line type="monotone" dataKey="choir" stroke="var(--accent)" strokeWidth={4} dot={{ r: 4 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </article>

        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Participation</span>
              <h2>Ministry strength by team</h2>
            </div>
            <IconArtwork name="choir-group" size={42} title="Participation" />
          </div>
          <div className="chart-shell">
            <ResponsiveContainer width="100%" height={280}>
              <BarChart data={participation} layout="vertical">
                <XAxis type="number" tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} />
                <YAxis
                  dataKey="ministry"
                  type="category"
                  tickLine={false}
                  axisLine={false}
                  tick={{ fill: "var(--text-secondary)" }}
                  width={96}
                />
                <Tooltip
                  contentStyle={{
                    background: "var(--card-bg)",
                    borderRadius: 16,
                    border: "1px solid var(--border-light)",
                    boxShadow: "6px 6px 16px var(--shadow)",
                  }}
                />
                <Bar dataKey="value" fill="var(--primary)" radius={[10, 10, 10, 10]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </article>
      </section>

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Finance trend</span>
            <h2>Collections and expenses by month</h2>
          </div>
          <IconArtwork name="presentation-screen" size={42} title="Finance trend" />
        </div>
        <div className="table-shell inset-panel">
          <table className="data-table">
            <thead>
              <tr>
                <th>Period</th>
                <th>Collections</th>
                <th>Expenses</th>
                <th>Variance</th>
              </tr>
            </thead>
            <tbody>
              {finance.length ? (
                finance.map((point) => (
                  <tr key={point.period}>
                    <td>{point.period}</td>
                    <td>{point.collections}</td>
                    <td>{point.expenses}</td>
                    <td>{(Number(point.collections) - Number(point.expenses)).toFixed(2)}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="4">No finance trend data is available yet.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
