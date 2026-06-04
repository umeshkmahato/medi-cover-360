export type AppProfile = 'local' | 'dev' | 'prod';

type ProfilePresentation = {
  label: string;
  chipColor: 'default' | 'primary' | 'secondary' | 'error' | 'info' | 'success' | 'warning';
  bannerColor: 'info' | 'warning' | 'success';
  showBanner: boolean;
  description: string;
};

const profile = (import.meta.env.VITE_APP_PROFILE || 'local') as AppProfile;
const appName = import.meta.env.VITE_APP_NAME || 'MediCover360';

const presentationMap: Record<AppProfile, ProfilePresentation> = {
  local: {
    label: 'LOCAL',
    chipColor: 'warning',
    bannerColor: 'warning',
    showBanner: true,
    description: 'Local profile active - using local development integrations and mocks.'
  },
  dev: {
    label: 'DEV',
    chipColor: 'info',
    bannerColor: 'info',
    showBanner: true,
    description: 'Development profile active - connected to shared development services.'
  },
  prod: {
    label: 'PROD',
    chipColor: 'success',
    bannerColor: 'success',
    showBanner: false,
    description: 'Production profile active.'
  }
};

export const appProfile = profile;
export const appDisplayName = appName;
export const appProfilePresentation = presentationMap[profile] || presentationMap.local;

