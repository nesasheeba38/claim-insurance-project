import { createContext, useContext, useEffect, useState } from "react";
import { authApi } from "../api/client.js";

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const session = authApi.current();
    if (session) setUser(session.user);
    setLoading(false);
  }, []);

  async function login(email, password) {
    const { user } = await authApi.login(email, password);
    setUser(user);
    return user;
  }
  async function register(payload) {
    const u = await authApi.register(payload);
    return u;
  }
  async function logout() {
    await authApi.logout();
    setUser(null);
  }

  const hasRole = (roles) => !!user && (Array.isArray(roles) ? roles.includes(user.role) : user.role === roles);

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
}