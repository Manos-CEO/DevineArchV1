import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import PrivateRoute from "./components/common/PrivateRoute";
import Layout from "./components/Layout";
import { useAuth } from "./contexts/AuthContext";
import Album from "./pages/Album";
import Dashboard from "./pages/Dashboard";
import Events from "./pages/Events";
import Finance from "./pages/Finance";
import Library from "./pages/Library";
import Login from "./pages/Login";
import Members from "./pages/Members";
import Reminders from "./pages/Reminders";
import Reports from "./pages/Reports";
import SongSchedule from "./pages/SongSchedule";

function HomeRedirect() {
  const { user } = useAuth();
  return <Navigate to={user ? "/dashboard" : "/login"} replace />;
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomeRedirect />} />
        <Route path="/login" element={<Login />} />
        <Route element={<PrivateRoute />}>
          <Route element={<Layout />}>
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/members" element={<Members />} />
            <Route path="/events" element={<Events />} />
            <Route path="/donations" element={<Navigate to="/finance" replace />} />
            <Route path="/expenses" element={<Navigate to="/finance" replace />} />
            <Route path="/notifications" element={<Navigate to="/reminders" replace />} />
            <Route path="/schedule" element={<SongSchedule />} />
            <Route path="/reminders" element={<Reminders />} />
            <Route path="/album" element={<Album />} />
            <Route path="/library" element={<Library />} />
            <Route path="/finance" element={<Finance />} />
            <Route path="/reports" element={<Reports />} />
          </Route>
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
