import { useEffect, useEffectEvent } from "react";

export default function Modal({ open, title, description, children, onClose, actions }) {
  const onEscape = useEffectEvent((event) => {
    if (event.key === "Escape") {
      onClose();
    }
  });

  useEffect(() => {
    if (!open) {
      return undefined;
    }

    const handleKeyDown = (event) => onEscape(event);
    document.addEventListener("keydown", handleKeyDown);

    return () => {
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [open]);

  if (!open) {
    return null;
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div
        className="modal-card"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="modal-card__header">
          <div>
            <h2 id="modal-title">{title}</h2>
            {description ? <p>{description}</p> : null}
          </div>
          <button type="button" className="button button--ghost" onClick={onClose}>
            Close
          </button>
        </div>
        <div className="modal-card__body">{children}</div>
        {actions ? <div className="modal-card__actions">{actions}</div> : null}
      </div>
    </div>
  );
}
