import React from 'react';
import { SystemInfo } from '../types/Grade';
import { useSystemInfo } from '../hooks/useSystemInfo';

const Footer: React.FC = () => {
  const { info, isConnected, loading } = useSystemInfo(30000); // Refresh every 30 seconds

  const formatUptime = (milliseconds: number): string => {
    const seconds = Math.floor(milliseconds / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);
    const days = Math.floor(hours / 24);

    if (days > 0) return `${days}d ${hours % 24}h`;
    if (hours > 0) return `${hours}h ${minutes % 60}m`;
    if (minutes > 0) return `${minutes}m`;
    return `${seconds}s`;
  };

  return (
    <footer className="app-footer">
      <div className="footer-content">
        {loading ? (
          <p className="footer-loading">Loading system info...</p>
        ) : !isConnected ? (
          <div className="footer-disconnected">
            <span className="status-indicator offline">●</span>
            <p className="footer-message">
              Temporalmente sin conexión con el servidor. Disculpe los inconvenientes, estamos trabajando en ello.
            </p>
          </div>
        ) : info ? (
          <div className="footer-connected">
            <span className="status-indicator online">●</span>
            <div className="footer-info">
              <span className="footer-item">
                <strong>Java:</strong> {info.javaVersion}
              </span>
              <span className="footer-separator">|</span>
              <span className="footer-item">
                <strong>Kotlin:</strong> {info.kotlinVersion}
              </span>
              <span className="footer-separator">|</span>
              <span className="footer-item">
                <strong>Spring Boot:</strong> {info.springBootVersion}
              </span>
              <span className="footer-separator">|</span>
              <span className="footer-item">
                <strong>Uptime:</strong> {formatUptime(info.uptime)}
              </span>
              <span className="footer-separator">|</span>
              <span className="footer-item">
                <strong>Env:</strong> {info.environment}
              </span>
            </div>
          </div>
        ) : (
          <p>System information unavailable</p>
        )}
      </div>
      <div className="footer-bottom">
        <p>Grade Calculator App • Built with Spring Boot & React</p>
      </div>
    </footer>
  );
};

export default Footer;
