import { useEffect, useState } from "react";
import Modal from "../components/Modal";
import IconArtwork from "../components/IconArtwork";
import StatusDot from "../components/StatusDot";
import api from "../api/axios";
import { reminderChannelOptions, reminderInitialState } from "../data/uiConfig";

const notificationInitialState = {
  recipient: "",
  channel: "SMS",
  message: "",
};

function formatChannel(value) {
  return value?.replace(/_/g, " ") || "";
}

export default function Reminders() {
  const [reminders, setReminders] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [draft, setDraft] = useState(reminderInitialState);
  const [notificationDraft, setNotificationDraft] = useState(notificationInitialState);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isNotificationModalOpen, setIsNotificationModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [sendingNotification, setSendingNotification] = useState(false);
  const [error, setError] = useState("");

  const fetchReminders = async () => {
    const [remindersResponse, notificationsResponse] = await Promise.all([
      api.get("/reminders"),
      api.get("/notifications"),
    ]);
    setReminders(remindersResponse.data || []);
    setNotifications(notificationsResponse.data || []);
  };

  useEffect(() => {
    const load = async () => {
      try {
        await fetchReminders();
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Reminder data could not be loaded.");
      }
    };

    load();
  }, []);

  const openCreate = () => {
    setDraft(reminderInitialState);
    setIsModalOpen(true);
  };

  const openEdit = (reminder) => {
    setDraft({
      id: reminder.id,
      title: reminder.title || "",
      groupName: reminder.groupName || "Parish Choir",
      scheduleLabel: reminder.scheduleLabel || "",
      message: reminder.message || "",
      channel: reminder.channel || "SMS",
      enabled: Boolean(reminder.enabled),
    });
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setDraft(reminderInitialState);
    setIsModalOpen(false);
    setSaving(false);
  };

  const closeNotificationModal = () => {
    setNotificationDraft(notificationInitialState);
    setIsNotificationModalOpen(false);
    setSendingNotification(false);
  };

  const handleChange = (event) => {
    const { name, value, type, checked } = event.target;
    setDraft((currentDraft) => ({
      ...currentDraft,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleNotificationChange = (event) => {
    const { name, value } = event.target;
    setNotificationDraft((currentDraft) => ({
      ...currentDraft,
      [name]: value,
    }));
  };

  const handleSave = async () => {
    if (!draft.title.trim() || !draft.scheduleLabel.trim()) {
      setError("Reminder title and schedule are required.");
      return;
    }

    setSaving(true);
    try {
      const payload = {
        title: draft.title.trim(),
        groupName: draft.groupName.trim(),
        scheduleLabel: draft.scheduleLabel.trim(),
        message: draft.message.trim(),
        channel: draft.channel,
        enabled: draft.enabled,
      };
      const response = draft.id
        ? await api.put(`/reminders/${draft.id}`, payload)
        : await api.post("/reminders", payload);
      setReminders((currentReminders) => {
        if (draft.id) {
          return currentReminders.map((item) => (item.id === draft.id ? response.data : item));
        }
        return [response.data, ...currentReminders];
      });
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Reminder could not be saved.");
    }
  };

  const handleDelete = async () => {
    if (!draft.id) {
      return;
    }

    setSaving(true);
    try {
      await api.delete(`/reminders/${draft.id}`);
      setReminders((currentReminders) => currentReminders.filter((item) => item.id !== draft.id));
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Reminder could not be deleted.");
    }
  };

  const toggleReminder = async (reminder) => {
    try {
      const response = await api.put(`/reminders/${reminder.id}`, {
        title: reminder.title,
        groupName: reminder.groupName,
        scheduleLabel: reminder.scheduleLabel,
        message: reminder.message,
        channel: reminder.channel,
        enabled: !reminder.enabled,
      });
      setReminders((currentReminders) =>
        currentReminders.map((item) => (item.id === reminder.id ? response.data : item)),
      );
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Reminder could not be updated.");
    }
  };

  const sendNotification = async () => {
    if (!notificationDraft.recipient.trim() || !notificationDraft.message.trim()) {
      setError("Notification recipient and message are required.");
      return;
    }

    setSendingNotification(true);
    try {
      await api.post("/notifications", {
        channel: notificationDraft.channel,
        recipient: notificationDraft.recipient.trim(),
        message: notificationDraft.message.trim(),
      });
      await fetchReminders();
      setError("");
      closeNotificationModal();
    } catch (requestError) {
      setSendingNotification(false);
      setError(requestError.response?.data?.message || "Notification could not be queued.");
    }
  };

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Practice reminders</span>
          <h2>Multi-channel rehearsal reminders from the live notification workflow.</h2>
          <p>Each reminder card now reflects the persisted channel, message, and enabled state from the backend.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--secondary" onClick={() => fetchReminders().catch(() => {})}>
            Refresh reminders
          </button>
          <button type="button" className="button button--secondary" onClick={() => setIsNotificationModalOpen(true)}>
            Send notification
          </button>
          <button type="button" className="button button--primary" onClick={openCreate}>
            Add reminder
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="card-grid card-grid--three">
        {reminders.length ? (
          reminders.map((reminder) => (
            <article key={reminder.id} className="skeuo-card reminder-card">
              <div className="section-header">
                <div>
                  <span className="eyebrow">{reminder.groupName}</span>
                  <h2>{reminder.title}</h2>
                </div>
                <IconArtwork name="bell" size={42} title="Reminder" />
              </div>
              <div className="stack-list">
                <div className="inset-panel compact-row">
                  <strong>{reminder.scheduleLabel}</strong>
                  <StatusDot status={reminder.enabled ? "Active" : "Inactive"} label={formatChannel(reminder.channel)} />
                </div>
                <p>{reminder.message}</p>
                <label className="toggle-row">
                  <span>Reminder enabled</span>
                  <span className={`toggle ${reminder.enabled ? "is-on" : ""}`}>
                    <input
                      type="checkbox"
                      checked={reminder.enabled}
                      onChange={() => toggleReminder(reminder)}
                    />
                    <span className="toggle__track">
                      <span className="toggle__knob" />
                    </span>
                  </span>
                </label>
                <button type="button" className="button button--ghost" onClick={() => openEdit(reminder)}>
                  Edit reminder
                </button>
              </div>
            </article>
          ))
        ) : (
          <article className="skeuo-card">
            <p>No reminders have been created yet.</p>
          </article>
        )}
      </section>

      <section className="skeuo-card">
        <div className="section-header">
          <div>
            <span className="eyebrow">Delivery queue</span>
            <h2>Recent notification jobs</h2>
          </div>
          <div className="inset-panel compact-row">{notifications.length} queued or delivered</div>
        </div>
        <div className="table-shell inset-panel">
          <table className="data-table">
            <thead>
              <tr>
                <th>Channel</th>
                <th>Recipient</th>
                <th>Status</th>
                <th>Retries</th>
                <th>Message</th>
              </tr>
            </thead>
            <tbody>
              {notifications.length ? (
                notifications.map((notification) => (
                  <tr key={notification.id}>
                    <td>{formatChannel(notification.channel)}</td>
                    <td>{notification.recipient}</td>
                    <td>
                      <StatusDot status={notification.status === "SENT" ? "Active" : notification.status === "FAILED" ? "Inactive" : "Pending"} label={notification.status} subtle />
                    </td>
                    <td>{notification.retryCount}</td>
                    <td>{notification.message}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="5">No notifications have been queued yet.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <Modal
        open={isModalOpen}
        onClose={closeModal}
        title={draft.id ? "Edit reminder" : "Create reminder"}
        description="Reminder updates write directly to the practice reminder registry."
        actions={
          <>
            {draft.id ? (
              <button type="button" className="button button--ghost" onClick={handleDelete} disabled={saving}>
                Delete reminder
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeModal} disabled={saving}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={handleSave} disabled={saving}>
              {saving ? "Saving…" : "Save reminder"}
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
            <span className="ui-label">Group name</span>
            <input className="input" name="groupName" value={draft.groupName} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Schedule</span>
            <input className="input" name="scheduleLabel" value={draft.scheduleLabel} onChange={handleChange} />
          </label>
          <label>
            <span className="ui-label">Channel</span>
            <select className="input" name="channel" value={draft.channel} onChange={handleChange}>
              {reminderChannelOptions.map((channel) => (
                <option key={channel} value={channel}>
                  {formatChannel(channel)}
                </option>
              ))}
            </select>
          </label>
          <label className="toggle-row">
            <span>Enabled</span>
            <input type="checkbox" name="enabled" checked={draft.enabled} onChange={handleChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Message</span>
            <textarea className="input" name="message" value={draft.message} onChange={handleChange} rows="5" />
          </label>
        </div>
      </Modal>

      <Modal
        open={isNotificationModalOpen}
        onClose={closeNotificationModal}
        title="Queue notification"
        description="Send a live SMS, WhatsApp, or email job through the backend delivery queue."
        actions={
          <>
            <button type="button" className="button button--ghost" onClick={closeNotificationModal} disabled={sendingNotification}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={sendNotification} disabled={sendingNotification}>
              {sendingNotification ? "Queueing…" : "Queue notification"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Channel</span>
            <select className="input" name="channel" value={notificationDraft.channel} onChange={handleNotificationChange}>
              {reminderChannelOptions.map((channel) => (
                <option key={channel} value={channel}>
                  {formatChannel(channel)}
                </option>
              ))}
            </select>
          </label>
          <label>
            <span className="ui-label">Recipient</span>
            <input className="input" name="recipient" value={notificationDraft.recipient} onChange={handleNotificationChange} />
          </label>
          <label className="form-grid__full">
            <span className="ui-label">Message</span>
            <textarea className="input" name="message" value={notificationDraft.message} onChange={handleNotificationChange} rows="5" />
          </label>
        </div>
      </Modal>
    </div>
  );
}
