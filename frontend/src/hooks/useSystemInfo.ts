import { useState, useEffect } from 'react';
import { SystemInfo } from '../types/Grade';
import { systemService, isBackendAvailable } from '../services/gradeService';

interface SystemState {
  info: SystemInfo | null;
  isConnected: boolean;
  loading: boolean;
  error: string | null;
}

export const useSystemInfo = (refreshInterval: number = 30000) => {
  const [state, setState] = useState<SystemState>({
    info: null,
    isConnected: false,
    loading: true,
    error: null,
  });

  const fetchSystemInfo = async () => {
    try {
      const available = await isBackendAvailable();
      
      if (!available) {
        setState({
          info: null,
          isConnected: false,
          loading: false,
          error: 'Backend not available',
        });
        return;
      }

      const info = await systemService.getSystemInfo();
      setState({
        info,
        isConnected: true,
        loading: false,
        error: null,
      });
    } catch (error: any) {
      setState({
        info: null,
        isConnected: false,
        loading: false,
        error: error.message || 'Failed to fetch system info',
      });
    }
  };

  useEffect(() => {
    fetchSystemInfo();

    // Set up interval to refresh system info
    const interval = setInterval(fetchSystemInfo, refreshInterval);

    return () => clearInterval(interval);
  }, [refreshInterval]);

  return { ...state, refresh: fetchSystemInfo };
};

export default useSystemInfo;
