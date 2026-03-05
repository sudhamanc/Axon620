import React from 'react';
import {
  AppBar,
  Toolbar,
  IconButton,
  Typography,
  Box,
  Avatar,
  InputBase,
  Chip,
  Tooltip,
  Menu,
  MenuItem,
  Badge,
} from '@mui/material';
import {
  Menu as MenuIcon,
  Search as SearchIcon,
  Notifications as NotifIcon,
  DarkMode,
  LightMode,
  Hub as HubIcon,
} from '@mui/icons-material';
import { useAppDispatch, useAppSelector } from '../store/store';
import { toggleSidebar, setThemeMode, setGlobalSearchQuery } from '../store/uiSlice';
import Sidebar from './Sidebar';

const Layout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const dispatch = useAppDispatch();
  const { sidebarOpen, themeMode } = useAppSelector((s) => s.ui);
  const [anchorEl, setAnchorEl] = React.useState<null | HTMLElement>(null);

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      {/* Header */}
      <AppBar
        position="fixed"
        elevation={0}
        sx={{
          zIndex: (theme) => theme.zIndex.drawer + 1,
          borderBottom: '1px solid',
          borderColor: 'divider',
          backgroundColor: 'background.paper',
          color: 'text.primary',
        }}
      >
        <Toolbar sx={{ gap: 1 }}>
          <IconButton edge="start" onClick={() => dispatch(toggleSidebar())}>
            <MenuIcon />
          </IconButton>

          <HubIcon color="primary" sx={{ fontSize: 28 }} />
          <Typography variant="h6" fontWeight={700} color="primary" sx={{ mr: 2 }}>
            Axon620
          </Typography>

          <Chip label="TMF 620" size="small" variant="outlined" color="primary" />

          {/* Search */}
          <Box
            sx={{
              display: 'flex',
              alignItems: 'center',
              backgroundColor: 'action.hover',
              borderRadius: 2,
              px: 2,
              py: 0.5,
              ml: 3,
              flex: 1,
              maxWidth: 480,
            }}
          >
            <SearchIcon fontSize="small" color="action" />
            <InputBase
              placeholder="Search catalogs, offerings, specs..."
              sx={{ ml: 1, flex: 1, fontSize: 14 }}
              onChange={(e) => dispatch(setGlobalSearchQuery(e.target.value))}
            />
            <Typography variant="caption" color="text.secondary" sx={{ ml: 1, opacity: 0.6 }}>
              Ctrl+K
            </Typography>
          </Box>

          <Box sx={{ flexGrow: 1 }} />

          {/* Theme toggle */}
          <Tooltip title={themeMode === 'light' ? 'Dark mode' : 'Light mode'}>
            <IconButton
              onClick={() => dispatch(setThemeMode(themeMode === 'light' ? 'dark' : 'light'))}
            >
              {themeMode === 'light' ? <DarkMode /> : <LightMode />}
            </IconButton>
          </Tooltip>

          {/* Notifications */}
          <Tooltip title="Notifications">
            <IconButton>
              <Badge badgeContent={3} color="error">
                <NotifIcon />
              </Badge>
            </IconButton>
          </Tooltip>

          {/* User */}
          <Tooltip title="Account">
            <IconButton onClick={(e) => setAnchorEl(e.currentTarget)}>
              <Avatar sx={{ width: 32, height: 32, bgcolor: 'primary.main', fontSize: 14 }}>PM</Avatar>
            </IconButton>
          </Tooltip>

          <Menu
            anchorEl={anchorEl}
            open={Boolean(anchorEl)}
            onClose={() => setAnchorEl(null)}
            transformOrigin={{ horizontal: 'right', vertical: 'top' }}
            anchorOrigin={{ horizontal: 'right', vertical: 'bottom' }}
          >
            <MenuItem disabled>
              <Typography variant="body2" fontWeight={600}>
                Product Manager
              </Typography>
            </MenuItem>
            <MenuItem>Profile</MenuItem>
            <MenuItem>Settings</MenuItem>
            <MenuItem>Sign Out</MenuItem>
          </Menu>
        </Toolbar>
      </AppBar>

      {/* Sidebar */}
      <Sidebar />

      {/* Main content */}
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          p: 3,
          mt: 8,
          ml: sidebarOpen ? '0px' : 0,
          transition: 'margin-left 225ms cubic-bezier(0, 0, 0.2, 1)',
          backgroundColor: 'background.default',
          minHeight: 'calc(100vh - 64px)',
        }}
      >
        {children}
      </Box>
    </Box>
  );
};

export default Layout;
