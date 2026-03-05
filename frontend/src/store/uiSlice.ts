import { createSlice, PayloadAction } from '@reduxjs/toolkit';

type ThemeMode = 'light' | 'dark';

interface UIState {
  sidebarOpen: boolean;
  sidebarWidth: number;
  themeMode: ThemeMode;
  breadcrumbs: { label: string; path?: string }[];
  globalSearchQuery: string;
  activeTab: string;
}

const initialState: UIState = {
  sidebarOpen: true,
  sidebarWidth: 280,
  themeMode: (localStorage.getItem('axon620_theme') as ThemeMode) || 'light',
  breadcrumbs: [],
  globalSearchQuery: '',
  activeTab: '',
};

const uiSlice = createSlice({
  name: 'ui',
  initialState,
  reducers: {
    toggleSidebar(state) {
      state.sidebarOpen = !state.sidebarOpen;
    },
    setSidebarOpen(state, action: PayloadAction<boolean>) {
      state.sidebarOpen = action.payload;
    },
    setThemeMode(state, action: PayloadAction<ThemeMode>) {
      state.themeMode = action.payload;
      localStorage.setItem('axon620_theme', action.payload);
    },
    setBreadcrumbs(state, action: PayloadAction<{ label: string; path?: string }[]>) {
      state.breadcrumbs = action.payload;
    },
    setGlobalSearchQuery(state, action: PayloadAction<string>) {
      state.globalSearchQuery = action.payload;
    },
    setActiveTab(state, action: PayloadAction<string>) {
      state.activeTab = action.payload;
    },
  },
});

export const {
  toggleSidebar,
  setSidebarOpen,
  setThemeMode,
  setBreadcrumbs,
  setGlobalSearchQuery,
  setActiveTab,
} = uiSlice.actions;

export default uiSlice.reducer;
