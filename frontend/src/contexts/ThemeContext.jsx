/* eslint-disable react-refresh/only-export-components */
import { createContext, startTransition, useContext, useEffect, useState } from "react";

const ThemeContext = createContext();

export const useTheme = () => useContext(ThemeContext);

export const ThemeProvider = ({ children }) => {
  const [mode, setMode] = useState(() => {
    const saved = localStorage.getItem("theme-mode");
    if (saved === "day" || saved === "night") {
      return saved;
    }
    return window.matchMedia("(prefers-color-scheme: dark)").matches ? "night" : "day";
  });

  useEffect(() => {
    const root = document.documentElement;
    const body = document.body;

    root.setAttribute("data-theme", mode);
    root.style.colorScheme = mode === "night" ? "dark" : "light";
    localStorage.setItem("theme-mode", mode);

    body.classList.add("theme-transitioning");
    const timeout = window.setTimeout(() => {
      body.classList.remove("theme-transitioning");
    }, 600);

    return () => {
      window.clearTimeout(timeout);
      body.classList.remove("theme-transitioning");
    };
  }, [mode]);

  const toggleTheme = () => {
    startTransition(() => {
      setMode((previousMode) => (previousMode === "night" ? "day" : "night"));
    });
  };

  return (
    <ThemeContext.Provider value={{ mode, isNight: mode === "night", toggleTheme }}>
      {children}
    </ThemeContext.Provider>
  );
};
