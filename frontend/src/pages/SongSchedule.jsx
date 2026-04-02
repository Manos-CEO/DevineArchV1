import { useEffect, useState } from "react";
import Modal from "../components/Modal";
import IconArtwork from "../components/IconArtwork";
import api from "../api/axios";
import { scheduleInitialState } from "../data/uiConfig";

function createSchedulePayload(schedule, songs) {
  return {
    title: schedule.title.trim(),
    note: schedule.note.trim() || null,
    serviceTime: schedule.serviceTime,
    songs: songs.map((song, index) => ({
      songId: song.id,
      positionIndex: index,
    })),
  };
}

export default function SongSchedule() {
  const [schedules, setSchedules] = useState([]);
  const [librarySongs, setLibrarySongs] = useState([]);
  const [draft, setDraft] = useState(scheduleInitialState);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const fetchData = async () => {
    const [scheduleResponse, libraryResponse] = await Promise.all([
      api.get("/schedules"),
      api.get("/library/songs"),
    ]);
    setSchedules(scheduleResponse.data || []);
    setLibrarySongs(libraryResponse.data || []);
  };

  useEffect(() => {
    const load = async () => {
      try {
        await fetchData();
        setError("");
      } catch (requestError) {
        setError(requestError.response?.data?.message || "Schedule data could not be loaded.");
      }
    };

    load();
  }, []);

  const persistSchedule = async (schedule, songs) => {
    const response = await api.put(`/schedules/${schedule.id}`, createSchedulePayload(schedule, songs));
    setSchedules((currentSchedules) =>
      currentSchedules.map((item) => (item.id === schedule.id ? response.data : item)),
    );
    return response.data;
  };

  const handleDragStart = (event, songId, sourceScheduleId = null) => {
    event.dataTransfer.setData("application/json", JSON.stringify({ songId, sourceScheduleId }));
  };

  const handleDrop = async (event, targetScheduleId) => {
    event.preventDefault();
    const payload = event.dataTransfer.getData("application/json");
    if (!payload) {
      return;
    }

    const { songId, sourceScheduleId } = JSON.parse(payload);
    const targetSchedule = schedules.find((schedule) => schedule.id === targetScheduleId);
    const sourceSchedule = sourceScheduleId
      ? schedules.find((schedule) => schedule.id === sourceScheduleId)
      : null;
    const draggedSong =
      sourceSchedule?.songs.find((song) => song.id === songId) ||
      librarySongs.find((song) => song.id === songId);

    if (!targetSchedule || !draggedSong) {
      return;
    }

    if (sourceScheduleId === targetScheduleId) {
      return;
    }

    if (targetSchedule.songs.some((song) => song.id === songId)) {
      return;
    }

    if (sourceSchedule && sourceSchedule.songs.length === 1) {
      setError("A service schedule must retain at least one song.");
      return;
    }

    try {
      if (sourceSchedule) {
        await persistSchedule(
          sourceSchedule,
          sourceSchedule.songs.filter((song) => song.id !== songId),
        );
      }

      await persistSchedule(targetSchedule, [...targetSchedule.songs, draggedSong]);
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Schedule could not be updated.");
      await fetchData().catch(() => {});
    }
  };

  const handleRemoveSong = async (schedule, songId) => {
    if (schedule.songs.length === 1) {
      setError("A service schedule must retain at least one song.");
      return;
    }

    try {
      await persistSchedule(
        schedule,
        schedule.songs.filter((song) => song.id !== songId),
      );
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Song could not be removed from the schedule.");
    }
  };

  const openCreate = () => {
    setDraft(scheduleInitialState);
    setIsModalOpen(true);
  };

  const openEdit = (schedule) => {
    setDraft({
      id: schedule.id,
      title: schedule.title || "",
      note: schedule.note || "",
      serviceTime: (schedule.serviceTime || "").slice(0, 5),
      songs: schedule.songs || [],
      firstSongId: schedule.songs?.[0]?.id ? String(schedule.songs[0].id) : "",
    });
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setDraft(scheduleInitialState);
    setIsModalOpen(false);
    setSaving(false);
  };

  const handleDraftChange = (event) => {
    const { name, value } = event.target;
    setDraft((currentDraft) => ({
      ...currentDraft,
      [name]: value,
    }));
  };

  const handleSaveSchedule = async () => {
    const selectedSong =
      draft.songs?.length
        ? draft.songs
        : librarySongs.filter((song) => String(song.id) === String(draft.firstSongId));

    if (!draft.title.trim() || !draft.serviceTime || !selectedSong.length) {
      setError("Schedule title, time, and at least one song are required.");
      return;
    }

    setSaving(true);
    try {
      if (draft.id) {
        const response = await api.put(
          `/schedules/${draft.id}`,
          createSchedulePayload(draft, draft.songs),
        );
        setSchedules((currentSchedules) =>
          currentSchedules.map((item) => (item.id === draft.id ? response.data : item)),
        );
      } else {
        const response = await api.post(
          "/schedules",
          createSchedulePayload(draft, selectedSong),
        );
        setSchedules((currentSchedules) => [...currentSchedules, response.data]);
      }
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Schedule could not be saved.");
    }
  };

  const handleDeleteSchedule = async () => {
    if (!draft.id) {
      return;
    }

    setSaving(true);
    try {
      await api.delete(`/schedules/${draft.id}`);
      setSchedules((currentSchedules) => currentSchedules.filter((schedule) => schedule.id !== draft.id));
      setError("");
      closeModal();
    } catch (requestError) {
      setSaving(false);
      setError(requestError.response?.data?.message || "Schedule could not be deleted.");
    }
  };

  return (
    <div className="page-stack">
      <section className="skeuo-card page-banner">
        <div>
          <span className="eyebrow">Song schedule</span>
          <h2>Drag live library songs into real service schedules.</h2>
          <p>The board now persists schedule changes through the backend schedule service.</p>
        </div>
        <div className="button-row">
          <button type="button" className="button button--secondary" onClick={() => fetchData().catch(() => {})}>
            Refresh board
          </button>
          <button type="button" className="button button--primary" onClick={openCreate}>
            Create schedule
          </button>
        </div>
      </section>

      {error ? <div className="inline-alert inset-panel">{error}</div> : null}

      <section className="schedule-layout">
        <article className="skeuo-card">
          <div className="section-header">
            <div>
              <span className="eyebrow">Song library</span>
              <h2>Drag from the pool</h2>
            </div>
            <IconArtwork name="lyric-leader" size={46} title="Lyric leader" />
          </div>
          <div className="stack-list">
            {librarySongs.length ? (
              librarySongs.map((song) => (
                <button
                  key={song.id}
                  type="button"
                  className="song-card"
                  draggable
                  onDragStart={(event) => handleDragStart(event, song.id)}
                >
                  <span className="song-chip">{song.number}</span>
                  <span className="song-card__body">
                    <strong>{song.title}</strong>
                    <small>
                      {song.source} • {song.musicalKey}
                    </small>
                  </span>
                </button>
              ))
            ) : (
              <div className="inset-panel">Create library songs first to build schedules.</div>
            )}
          </div>
        </article>

        <article className="schedule-columns">
          {schedules.length ? (
            schedules.map((schedule) => (
              <section
                key={schedule.id}
                className="skeuo-card schedule-column"
                onDragOver={(event) => event.preventDefault()}
                onDrop={(event) => handleDrop(event, schedule.id)}
              >
                <div className="section-header">
                  <div>
                    <span className="eyebrow">{schedule.note || "Service schedule"}</span>
                    <h2>
                      {schedule.serviceTime?.slice(0, 5)} {schedule.title}
                    </h2>
                  </div>
                  <div className="button-row">
                    <button type="button" className="button button--ghost" onClick={() => openEdit(schedule)}>
                      Edit
                    </button>
                    <IconArtwork name="music-note" size={42} title={schedule.title} />
                  </div>
                </div>
                <div className="inset-panel schedule-well">
                  {schedule.songs.map((song) => (
                    <div key={song.id} className="song-card" draggable onDragStart={(event) => handleDragStart(event, song.id, schedule.id)}>
                      <span className="song-chip">{song.number}</span>
                      <span className="song-card__body">
                        <strong>{song.title}</strong>
                        <small>
                          {song.source} • {song.musicalKey}
                        </small>
                      </span>
                      <button type="button" className="button button--ghost" onClick={() => handleRemoveSong(schedule, song.id)}>
                        Remove
                      </button>
                    </div>
                  ))}
                </div>
              </section>
            ))
          ) : (
            <section className="skeuo-card">
              <div className="inset-panel">No service schedules have been created yet.</div>
            </section>
          )}
        </article>
      </section>

      <Modal
        open={isModalOpen}
        onClose={closeModal}
        title={draft.id ? "Edit schedule" : "Create schedule"}
        description="Each schedule requires at least one song so the service order stays valid."
        actions={
          <>
            {draft.id ? (
              <button type="button" className="button button--ghost" onClick={handleDeleteSchedule} disabled={saving}>
                Delete schedule
              </button>
            ) : null}
            <button type="button" className="button button--ghost" onClick={closeModal} disabled={saving}>
              Cancel
            </button>
            <button type="button" className="button button--primary" onClick={handleSaveSchedule} disabled={saving}>
              {saving ? "Saving…" : "Save schedule"}
            </button>
          </>
        }
      >
        <div className="form-grid">
          <label>
            <span className="ui-label">Title</span>
            <input className="input" name="title" value={draft.title} onChange={handleDraftChange} />
          </label>
          <label>
            <span className="ui-label">Service time</span>
            <input className="input" type="time" name="serviceTime" value={draft.serviceTime} onChange={handleDraftChange} />
          </label>
          {!draft.id ? (
            <label>
              <span className="ui-label">Initial song</span>
              <select className="input" name="firstSongId" value={draft.firstSongId} onChange={handleDraftChange}>
                <option value="">Select one song</option>
                {librarySongs.map((song) => (
                  <option key={song.id} value={song.id}>
                    {song.number} {song.title}
                  </option>
                ))}
              </select>
            </label>
          ) : null}
          <label className="form-grid__full">
            <span className="ui-label">Note</span>
            <input className="input" name="note" value={draft.note} onChange={handleDraftChange} />
          </label>
        </div>
      </Modal>
    </div>
  );
}
