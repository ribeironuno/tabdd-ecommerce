import React, { createContext, useContext, useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(null);
  const [role, setRole] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    try {
      const storedToken = JSON.parse(localStorage.getItem("token"));
      console.log(storedToken)
      const storedRole = JSON.parse(localStorage.getItem("role"));
      if (storedToken && storedRole) {
        setToken(storedToken);
        setRole(storedRole);
      }
    } catch (err) {
      console.log(err);
    }
  }, []);

  const login = (token, role) => {
    setToken(token);
    setRole(role);
    localStorage.setItem("token", JSON.stringify(token));
    localStorage.setItem("role", JSON.stringify(role));
  };

  const logout = () => {
    setToken(null);
    localStorage.removeItem("token");
    navigate("/");
  };

  return (
    <AuthContext.Provider value={{ token, role, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
