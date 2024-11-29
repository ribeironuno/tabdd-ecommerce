import React, { createContext, useContext, useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    try {
      const storedToken = JSON.parse(localStorage.getItem("token"));
      if (storedToken) {
        setToken(storedToken);
      }
    } catch (err) {
      console.log(err);
    }
  }, []);

  const login = (token) => {
    setToken(token);
    localStorage.setItem("token", JSON.stringify(token));
  };

  const logout = () => {
    setToken(null);
    localStorage.removeItem("token");
    navigate("/");
  };

  return (
    <AuthContext.Provider value={{ token, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
