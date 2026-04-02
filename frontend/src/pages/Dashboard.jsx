import { useEffect, useState } from "react";
import { Area, AreaChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import IconArtwork from "../components/IconArtwork";
import ProgressBar from "../components/ProgressBar";
import StatusDot from "../components/StatusDot";
import api from "../api/axios";
import { dashboardQuickActions } from "../data/uiConfig";

function formatCurrency(amount) {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 0,
  }).format(Number(amount || 0));
}

function formatEventTime(startTime, endTime) {
  const start = new Date(startTime);
  const end = endTime ? new Date(endTime) : start;
  return `${start.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })} - ${end.toLocaleTimeString([], {
    hour: "2-digit",
    minute: "2-digit",
  })}`;
}

export default function Dashboard() {
  const [overview, setOverview] = useState(null);
  const [reports, setReports] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const [overviewResponse, reportsResponse] = await Promise.all([
          api.get("/dashboard/overview"),
          api.get("/reports/overview"),
        ]);
        setOverview(overviewResponse.data);
        setReports(reportsResponse.data);
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Dashboard data could not be loaded.");
      }
    };

    fetchDashboard();
  }, []);

  const stats = overview?.stats || {
    totalMembers: 0,
    totalDonations: 0,
    totalExpenses: 0,
    totalEvents: 0,
  };
  const participation = reports?.participation || [];
  const financeTrend = reports?.finance || [];
  const topParticipation = participation.reduce((max, item) => Math.max(max, item.value), 1);
  const scheduledSongs = (overview?.schedules || []).flatMap((schedule) =>
    schedule.songs.map((song) => ({
      ...song,
      service: schedule.title,
      note: schedule.note,
      serviceTime: schedule.serviceTime,
    })),
  );
  const statCards = [
    {
      label: "Registered Members",
      value: stats.totalMembers,
      detail: `${participation.length} ministry groups currently represented.`,
      icon: "choir-group",
    },
    {
      label: "Collections",
      value: formatCurrency(stats.totalDonations),
      detail: `${formatCurrency(stats.totalExpenses)} recorded as expense movement.`,
      icon: "offering-box",
    },
    {
      label: "Upcoming Events",
      value: stats.totalEvents,
      detail: `${overview?.upcomingEvents?.length || 0} in the next planning window.`,
      icon: "calendar",
    },
    {
      label: "Active Reminders",
      value: (overview?.reminders || []).filter((reminder) => reminder.enabled).length,
      detail: `${(overview?.schedules || []).length} service schedules ready for use.`,
      icon: "bell",
    },
  ];

  return (
    <div className="page-stack">
      <section className="skeuo-card module-hero">
        <div className="module-hero__copy">
          <span className="eyebrow">Choir command center</span>
          <h2>Plan worship with one real operational overview.</h2>
          <p>
            The dashboard now reads directly from the live backend for parish movement, schedules,
            finance flow, and reminder readiness.
          </p>
          <div className="stack-list">
            {dashboardQuickActions.map((action) => (
              <div key={action} className="inset-panel compact-row">
                <span className="ui-label">{action}</span>
              </div>
            ))}
          </div>
        </div>
        <div className="module-hero__cluster">
          <div className="hero-medallion">
            <IconArtwork name="service-schedule" size={94} title="Service schedule" />
          </div>
          <div className="inset-panel hero-note">
            <span className="eyebrow">Live overview</span>
            <strong>{overview?.upcomingEvents?.length || 0} upcoming events ready</strong>
            <p>{(overview?.reminders || []).filter((reminder) => reminder.enabled).length} reminders currently enabled across the parish.</p>
            <StatusDot
              status={error ? "Pending" : "Active"}
              label={error ? "Requires attention" : "Backend connected"}
            />
          </div>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="metric-grid">
        {statCards.map((stat, index) => (
          <article
            key={stat.label}
            className="skeuo-card metric-card animate-float-in"
            style={{ animationDelay: `${index * 80}ms` }}
          >
            <div className="metric-card__icon">
              <IconArtwork name={stat.icon} size={52} title={stat.label} />
            </div>
            <div>
              <span className="ui-label">{stat.label}</span>
              <strong className="metric-value">{stat.value}</strong>
              <p>{stat.detail}</p>
            </div>
          </article>
        ))}
      </section>

      <section className="dashboard-grid">
        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Upcoming events</span>
              <h2>Next movements in the parish week</h2>
            </div>
            <IconArtwork name="calendar" size={48} title="Calendar" />
          </div>
          <div className="stack-list">
            {(overview?.upcomingEvents || []).length ? (
              overview.upcomingEvents.map((event) => (
                <div key={event.id} className="inset-panel event-row">
                  <div className="calendar-badge">
                    <strong>{new Date(event.startTime).getDate()}</strong>
                    <span>{new Date(event.startTime).toLocaleDateString([], { month: "short" })}</span>
                  </div>
                  <div className="event-row__body">
                    <div className="event-row__title">
                      <h3>{event.title}</h3>
                      <StatusDot
                        status={event.type === "Service" ? "Active" : "Pending"}
                        label={event.type}
                        subtle
                      />
                    </div>
                    <p>{event.location || event.church?.name || "Parish campus"}</p>
                    <small>{formatEventTime(event.startTime, event.endTime)}</small>
                  </div>
                </div>
              ))
            ) : (
              <div className="inset-panel">No upcoming events have been scheduled yet.</div>
            )}
          </div>
        </article>

        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Collections pulse</span>
              <h2>Offerings versus outgoing costs</h2>
            </div>
            <IconArtwork name="offering-box" size={48} title="Finance" />
          </div>
          <div className="chart-shell">
            <ResponsiveContainer width="100%" height={240}>
              <AreaChart data={financeTrend}>
                <defs>
                  <linearGradient id="collectionFill" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" stopColor="var(--primary)" stopOpacity="0.85" />
                    <stop offset="100%" stopColor="var(--primary)" stopOpacity="0.05" />
                  </linearGradient>
                  <linearGradient id="expenseFill" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" stopColor="var(--accent)" stopOpacity="0.55" />
                    <stop offset="100%" stopColor="var(--accent)" stopOpacity="0.04" />
                  </linearGradient>
                </defs>
                <XAxis dataKey="period" tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} />
                <YAxis tickLine={false} axisLine={false} tick={{ fill: "var(--text-secondary)" }} width={44} />
                <Tooltip
                  cursor={{ stroke: "rgba(71,110,102,0.18)" }}
                  contentStyle={{
                    background: "var(--card-bg)",
                    borderRadius: 16,
                    border: "1px solid var(--border-light)",
                    boxShadow: "6px 6px 16px var(--shadow)",
                    color: "var(--text)",
                  }}
                />
                <Area type="monotone" dataKey="collections" stroke="var(--primary)" fill="url(#collectionFill)" strokeWidth={3} />
                <Area type="monotone" dataKey="expenses" stroke="var(--accent)" fill="url(#expenseFill)" strokeWidth={3} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </article>

        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Service songbook</span>
              <h2>Ready for the lectern</h2>
            </div>
            <IconArtwork name="music-note" size={48} title="Music" />
          </div>
          <div className="stack-list">
            {scheduledSongs.length ? (
              scheduledSongs.slice(0, 6).map((song) => (
                <div key={`${song.service}-${song.id}`} className="inset-panel song-row">
                  <div className="song-chip">{song.number}</div>
                  <div className="song-row__copy">
                    <h3>{song.title}</h3>
                    <p>{song.service}</p>
                  </div>
                  <div className="song-row__meta">
                    <span>{song.source}</span>
                    <strong>{song.musicalKey}</strong>
                  </div>
                </div>
              ))
            ) : (
              <div className="inset-panel">No service schedules have been created yet.</div>
            )}
          </div>
        </article>

        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Ministry participation</span>
              <h2>Choir and team readiness</h2>
            </div>
            <IconArtwork name="choir-group" size={48} title="Choir" />
          </div>
          <div className="stack-list">
            {participation.length ? (
              participation.map((item) => (
                <div key={item.ministry} className="inset-panel">
                  <div className="progress-head">
                    <strong>{item.ministry}</strong>
                    <span>{item.value}</span>
                  </div>
                  <ProgressBar value={Math.round((item.value / topParticipation) * 100)} tone="active" />
                </div>
              ))
            ) : (
              <div className="inset-panel">Participation metrics will appear after member assignments are recorded.</div>
            )}
          </div>
        </article>
      </section>
    </div>
  );
}
