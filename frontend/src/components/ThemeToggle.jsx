import { useTheme } from "../contexts/ThemeContext";

export default function ThemeToggle() {
  const { isNight, toggleTheme } = useTheme();

  return (
    <button
      type="button"
      className={`theme-toggle ${isNight ? "is-night" : "is-day"}`}
      onClick={toggleTheme}
      aria-label={`Switch to ${isNight ? "day" : "night"} mode`}
      aria-pressed={isNight}
    >
      <span className="theme-toggle__track">
        <span className="theme-toggle__stars" aria-hidden="true">
          <i />
          <i />
          <i />
        </span>
        <span className="theme-toggle__sun-rays" aria-hidden="true" />
        <span className="theme-toggle__knob" aria-hidden="true">
          <span className="theme-toggle__core" />
        </span>
      </span>
    </button>
  );
}
