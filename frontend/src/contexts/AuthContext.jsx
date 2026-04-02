/* eslint-disable react-refresh/only-export-components */
import { createContext, useContext, useState } from "react";
import { jwtDecode } from "jwt-decode";
import api from "../api/axios";

const AuthContext = createContext();

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const createUserFromToken = (decoded) => ({
    id: decoded.sub,
    tenantId: decoded.tenantId,
    tenantSubdomain: decoded.tenantSubdomain,
    role: decoded.role,
    email: decoded.email,
    username: decoded.username,
    churchId: decoded.churchId,
    branchId: decoded.branchId,
  });

  const readStoredUser = () => {
    const token = localStorage.getItem("token");
    if (!token) {
      return null;
    }

    try {
      const decoded = jwtDecode(token);
      if (decoded.exp * 1000 < Date.now()) {
        localStorage.removeItem("token");
        return null;
      }
      return createUserFromToken(decoded);
    } catch {
      localStorage.removeItem("token");
      return null;
    }
  };

  const [user, setUser] = useState(readStoredUser);
  const loading = false;

  const logout = () => {
    localStorage.removeItem("token");
    setUser(null);
  };

  const login = async (workspace, identifier, password) => {
    try {
      const res = await api.post("/auth/login", { workspace, identifier, password });
      const token = res.data.accessToken;
      localStorage.setItem("token", token);

      const decoded = jwtDecode(token);
      setUser(createUserFromToken(decoded));
      return { success: true };
    } catch (error) {
      console.error("Login failed", error);
      return {
        success: false,
        message: error.response?.data?.message || "Invalid workspace, username, or password.",
      };
    }
  };

  const initials = (user?.username || user?.email || "CH").slice(0, 2).toUpperCase();

  return (
    <AuthContext.Provider value={{ user, login, logout, loading, initials }}>
      {!loading && children}
    </AuthContext.Provider>
  );
};
