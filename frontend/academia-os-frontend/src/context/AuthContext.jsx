import { createContext, useContext, useState, useEffect } from 'react';
import api from '../api/axios';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [utilisateur, setUtilisateur] = useState(null);
  const [chargement, setChargement]   = useState(true);

  // Restaurer la session depuis localStorage au démarrage
  useEffect(() => {
    const token = localStorage.getItem('academia_token');
    const user  = localStorage.getItem('academia_user');
    if (token && user) {
      try {
        setUtilisateur(JSON.parse(user));
      } catch {
        localStorage.removeItem('academia_token');
        localStorage.removeItem('academia_user');
      }
    }
    setChargement(false);
  }, []);

  /**
   * Connexion : appelle POST /api/auth/login
   * Le backend répond : { succes, token, utilisateur }
   */
  const connexion = async (email, motDePasse) => {
    try {
      const res = await api.post('/api/auth/login', { email, motDePasse });
      const data = res.data;

      if (data.succes && data.token) {
        // Stocker le token et les infos utilisateur
        localStorage.setItem('academia_token', data.token);
        localStorage.setItem('academia_user', JSON.stringify(data.utilisateur));
        setUtilisateur(data.utilisateur);
        return { succes: true };
      }

      return { succes: false, message: data.message || 'Échec de la connexion' };
    } catch (error) {
      const msg = error.response?.data?.message || 'Erreur de connexion au serveur';
      return { succes: false, message: msg };
    }
  };

  const deconnexion = () => {
    localStorage.removeItem('academia_token');
    localStorage.removeItem('academia_user');
    setUtilisateur(null);
  };

  return (
    <AuthContext.Provider value={{ utilisateur, connexion, deconnexion, chargement }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);