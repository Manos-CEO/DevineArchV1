import { useDeferredValue, useEffect, useMemo, useState } from "react";
import Modal from "../components/Modal";
import IconArtwork from "../components/IconArtwork";
import StatusDot from "../components/StatusDot";
import api from "../api/axios";
import { eventInitialState, eventTypeOptions } from "../data/uiConfig";

const toneByType = {
  Service: "Active",
  Practice: "Pending",
  Rehearsal: "Pending",
  Meeting: "Inactive",
};

function toEventPayload(draft) {
  return {
    title: draft.title.trim(),
    type: draft.type,
    location: draft.location.trim() || null,
    description: draft.description.trim() || null,
    startTime: draft.startTime,
    endTime: draft.endTime || null,
    churchId: draft.churchId ? Number(draft.churchId) : null,
    branchId: draft.branchId ? Number(draft.branchId) : null,
    volunteerIds: [],
  };
}

function toDateTimeLocal(value) {
  if (!value) {
    return "";
  }
  const date = new Date(value);
  const offset = date.getTimezoneOffset();
  const localDate = new Date(date.getTime() - offset * 60000);
  return localDate.toISOString().slice(0, 16);
}

export default function Events() {
  const [events, setEvents] = useState([]);
  const [churches, setChurches] = useState([]);
  const [branches, setBranches] = useState([]);
  const [search, setSearch] = useState("");
  const [view, setView] = useState("calendar");
  const [draft, setDraft] = useState(eventInitialState);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const deferredSearch = useDeferredValue(search);

  const fetchEvents = async () => {
    const response = await api.get("/events");
    setEvents(response.data || []);
  };

  const fetchHierarchy = async () => {
    const [churchResponse, branchResponse] = await Promise.all([
      api.get("/hierarchy/churches"),
      api.get("/hierarchy/branches"),
    ]);
    setChurches(churchResponse.data || []);
    setBranches(branchResponse.data || []);
  };

  useEffect(() => {
    const load = async () => {
      try {
        await Promise.all([fetchEvents(), fetchHierarchy()]);
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Event data could not be loaded.");
      }
    };

    load();
  }, []);

  const filteredEvents = events.filter((event) => {
    const target = deferredSearch.trim().toLowerCase();
    if (!target) {
      return true;
    }
    return [event.title, event.type, event.location, event.description, event.church?.name, event.branch?.name]
      .filter(Boolean)
      .some((value) => value.toLowerCase().includes(target));
  });

  const filteredBranches = useMemo(() => {
    if (!draft.churchId) {
      return branches;
    }
    return branches.filter((branch) => String(branch.church?.id) === String(draft.churchId));
  }, [branches, draft.churchId]);

  const calendarDays = useMemo(() => {
    const monthStart = new Date();
    monthStart.setDate(1);
    monthStart.setHours(0, 0, 0, 0);
    const daysInMonth = new Date(monthStart.getFullYear(), monthStart.getMonth() + 1, 0).getDate();

    return Array.from({ length: daysInMonth }, (_, index) => {
      const dayNumber = index + 1;
      const items = filteredEvents.filter((event) => new Date(event.startTime).getDate() === dayNumber);
      const primaryEvent = items[0];
      return {
        day: dayNumber,
        title: primaryEvent?.title || "",
        mood: primaryEvent?.type?.toLowerCase() || "quiet",
        count: items.length,
      };
    });
  }, [filteredEvents]);

  const openCreate = () => {
    setDraft(eventInitialState);
    setIsModalOpen(true);
  };

  const openEdit = (event) => {
    setDraft({
      id: event.id,
      title: event.title || "",
      type: event.type || "Service",
      location: event.location || "",
      description: event.description || "",
      startTime: toDateTimeLocal(event.startTime),
      endTime: toDateTimeLocal(event.endTime),
      churchId: event.church?.id ? String(event.church.id) : "",
      branchId: event.branch?.id ? String(event.branch.id) : "",
    });
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setDraft(eventInitialState);
    setIsModalOpen(false);
    setSaving(false);
  };

  const handleChange = (event) => {
    const { name, value } = event.target;
    setDraft((currentDraft) => ({
      ...currentDraft,
      [name]: value,
      ...(name === "churchId" ? { branchId: "" } : {}),
    }));
  };

  const handleSave = async () => {
    if (!draft.title.trim() || !draft.startTime) {
      setError("Event title and start time are required.");
      return;
    }

    setSaving(true);
    try {
      const payload = toEventPayload(draft);
      const response = draft.id
        ? await api.put(`/events/${draft.id}`, payload)
        : await api.post("/events", payload);
      setEvents((currentEvents) => {
        if (draft.id) {
          return currentEvents.map((item) => (item.id === draft.id ? response.data : item));
        }
        return [response.data, ...currentEvents];
      });
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Event could not be saved.");
    }
  };

  const handleDelete = async () => {
    if (!draft.id) {
      return;
    }

    setSaving(true);
    try {
      await api.delete(`/events/${draft.id}`);
      setEvents((currentEvents) => currentEvents.filter((item) => item.id !== draft.id));
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Event could not be deleted.");
    }
  };

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Events board</span>
          <h2>Calendar and list views driven by live parish scheduling.</h2>
          <p>Every service, rehearsal, practice, and meeting now comes from the backend event registry.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--primary" onClick={openCreate}>
            Add event
          </button>
          <button type="button" className="button button--secondary" onClick={() => fetchEvents().catch(() => {})}>
            Refresh
          </button>
          <button
            type="button"
            className={`button ${view === "calendar" ? "button--primary" : "button--secondary"}`}
            onClick={() => setView("calendar")}
          >
            Calendar view
          </button>
          <button
            type="button"
            className={`button ${view === "list" ? "button--primary" : "button--secondary"}`}
            onClick={() => setView("list")}
          >
            List view
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Planner</span>
            <h2>Current event schedule</h2>
          </div>
          <div className="toolbar-input">
            <label className="ui-label" htmlFor="event-search">
              Search
            </label>
            <input
              id="event-search"
              className="input"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Service, location, church, or type"
            />
          </div>
        </div>

        {view === "calendar" ? (
          <div className="events-board">
            <div className="calendar-grid inset-panel">
              {calendarDays.map((day) => (
                <article key={day.day} className={`calendar-cell calendar-cell--${day.mood}`}>
                  <span className="calendar-cell__day">{day.day}</span>
                  {day.title ? <strong>{day.title}</strong> : <small>Open</small>}
                  {day.count > 1 ? <small>{day.count} events</small> : null}
                </article>
              ))}
            </div>
            <div className="stack-list">
              {filteredEvents.length ? (
                filteredEvents.map((event) => (
                  <article key={event.id} className="inset-panel event-card">
                    <div className="event-card__header">
                      <div className="calendar-badge">
                        <strong>{new Date(event.startTime).getDate()}</strong>
                        <span>{new Date(event.startTime).toLocaleDateString([], { month: "short" })}</span>
                      </div>
                      <div className="event-card__copy">
                        <h3>{event.title}</h3>
                        <p>{event.location || event.church?.name || "Parish campus"}</p>
                      </div>
                      <IconArtwork name="calendar" size={38} title={event.type} />
                    </div>
                    <div className="event-card__meta">
                      <StatusDot status={toneByType[event.type] || "Pending"} label={event.type} />
                      <span>{event.branch?.name || "All branches"}</span>
                      <span>{new Date(event.startTime).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</span>
                    </div>
                    <p>{event.description || "No additional notes recorded yet."}</p>
                    <div className="button-row">
                      <button type="button" className="button button--ghost" onClick={() => openEdit(event)}>
                        Edit
                      </button>
                    </div>
                  </article>
                ))
              ) : (
                <div className="inset-panel">No events match the current filter.</div>
              )}
            </div>
          </div>
        ) : (
          <div className="card-grid card-grid--two">
            {filteredEvents.length ? (
              filteredEvents.map((event) => (
                <article key={event.id} className="inset-panel event-card">
                  <div className="event-card__header">
                    <div className="calendar-badge">
                      <strong>{new Date(event.startTime).getDate()}</strong>
                      <span>{new Date(event.startTime).toLocaleDateString([], { month: "short" })}</span>
                    </div>
                    <div className="event-card__copy">
                      <h3>{event.title}</h3>
                      <p>{event.location || event.church?.name || "Parish campus"}</p>
                    </div>
                  </div>
                  <div className="event-card__meta">
                    <StatusDot status={toneByType[event.type] || "Pending"} label={event.type} />
                    <span>{new Date(event.startTime).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</span>
                    <span>{event.branch?.name || "All branches"}</span>
                  </div>
                  <p>{event.description || "No additional notes recorded yet."}</p>
                  <button type="button" className="button button--ghost" onClick={() => openEdit(event)}>
                    Edit event
                  </button>
                </article>
              ))
            ) : (
              <div className="inset-panel">No events match the current filter.</div>
            )}
          </div>
        )}
      </section>

      <Modal
        open={isModalOpen}
        onClose={closeModal}
        title={draft.id ? "Edit event" : "Create event"}
        description="Event changes are saved directly to the live schedule."
        actions={
          <>
            {draft.id ? (
              <button type="button" className="button button--ghost" onClick={handleDelete} disabled={saving}>
                Delete event
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeModal} disabled={saving}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={handleSave} disabled={saving}>
              {saving ? "Saving…" : "Save event"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Title</span>
            <input className="input" name="title" value={draft.title} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Type</span>
            <select className="input" name="type" value={draft.type} onChange={handleChange}>
              {eventTypeOptions.map((type) => (
                <option key={type} value={type}>
                  {type}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Start time</span>
            <input className="input" type="datetime-local" name="startTime" value={draft.startTime} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">End time</span>
            <input className="input" type="datetime-local" name="endTime" value={draft.endTime} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Location</span>
            <input className="input" name="location" value={draft.location} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Church</span>
            <select className="input" name="churchId" value={draft.churchId} onChange={handleChange}>
              <option value="">Default church</option>
              {churches.map((church) => (
                <option key={church.id} value={church.id}>
                  {church.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Branch</span>
            <select className="input" name="branchId" value={draft.branchId} onChange={handleChange}>
              <option value="">Default branch</option>
              {filteredBranches.map((branch) => (
                <option key={branch.id} value={branch.id}>
                  {branch.name}
                </option>
              ))}
            </select>
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Description</span>
            <textarea className="input" name="description" value={draft.description} onChange={handleChange} rows="4" />
          </label>
        </div>
      </Modal>
    </div>
  );
}
