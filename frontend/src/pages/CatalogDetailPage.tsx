import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Box,
  Typography,
  Card,
  CardContent,
  Grid,
  TextField,
  Button,
  Chip,
  List,
  ListItem,
  ListItemText,
  Divider,
  Alert,
  CircularProgress,
} from '@mui/material';
import { ArrowBack, Save } from '@mui/icons-material';
import { useForm, Controller } from 'react-hook-form';
import { catalogService, lifecycleService } from '../services/catalogService';
import type { ProductCatalog } from '../types/tmf620';
import {
  LifecycleStatus,
  LIFECYCLE_COLORS,
  LIFECYCLE_TRANSITIONS,
} from '../types/tmf620';

interface EditFormData {
  name: string;
  description: string;
}

const CatalogDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [catalog, setCatalog] = useState<ProductCatalog | null>(null);
  const [loadingState, setLoadingState] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const { control, handleSubmit, reset } = useForm<EditFormData>({
    defaultValues: { name: '', description: '' },
  });

  useEffect(() => {
    if (!id) return;
    setLoadingState(true);
    catalogService
      .get(id)
      .then((data) => {
        setCatalog(data);
        reset({ name: data.name, description: data.description || '' });
      })
      .catch(() => setError('Failed to load catalog'))
      .finally(() => setLoadingState(false));
  }, [id, reset]);

  const handleSave = async (data: EditFormData) => {
    if (!id) return;
    setSaving(true);
    setError(null);
    try {
      const updated = await catalogService.update(id, {
        name: data.name,
        description: data.description,
      });
      setCatalog(updated);
      setSuccess('Catalog updated successfully');
      setTimeout(() => setSuccess(null), 3000);
    } catch {
      setError('Failed to update catalog');
    } finally {
      setSaving(false);
    }
  };

  const handleTransition = async (targetStatus: LifecycleStatus) => {
    if (!id) return;
    try {
      await lifecycleService.transition('catalog', id, targetStatus);
      const updated = await catalogService.get(id);
      setCatalog(updated);
      setSuccess(`Status changed to ${targetStatus}`);
      setTimeout(() => setSuccess(null), 3000);
    } catch {
      setError('Failed to transition status');
    }
  };

  if (loadingState) {
    return (
      <Box display="flex" justifyContent="center" py={8}>
        <CircularProgress />
      </Box>
    );
  }

  if (!catalog) {
    return (
      <Box>
        <Alert severity="error">{error || 'Catalog not found'}</Alert>
        <Button startIcon={<ArrowBack />} onClick={() => navigate('/catalogs')} sx={{ mt: 2 }}>
          Back to Catalogs
        </Button>
      </Box>
    );
  }

  const currentStatus = catalog.lifecycleStatus as LifecycleStatus | undefined;
  const validTransitions = currentStatus
    ? LIFECYCLE_TRANSITIONS[currentStatus] || []
    : [];

  return (
    <Box>
      <Button startIcon={<ArrowBack />} onClick={() => navigate('/catalogs')} sx={{ mb: 2 }}>
        Back to Catalogs
      </Button>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}
      {success && (
        <Alert severity="success" sx={{ mb: 2 }} onClose={() => setSuccess(null)}>
          {success}
        </Alert>
      )}

      <Grid container spacing={3}>
        {/* Edit Form */}
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>
                Catalog Details
              </Typography>
              <form onSubmit={handleSubmit(handleSave)}>
                <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                  <Controller
                    name="name"
                    control={control}
                    rules={{ required: 'Name is required' }}
                    render={({ field, fieldState }) => (
                      <TextField
                        {...field}
                        label="Name"
                        fullWidth
                        error={!!fieldState.error}
                        helperText={fieldState.error?.message}
                      />
                    )}
                  />
                  <Controller
                    name="description"
                    control={control}
                    render={({ field }) => (
                      <TextField
                        {...field}
                        label="Description"
                        fullWidth
                        multiline
                        rows={3}
                      />
                    )}
                  />
                  <Box>
                    <Typography variant="body2" color="text.secondary" gutterBottom>
                      Catalog Type
                    </Typography>
                    <Typography>{catalog.catalogType || '-'}</Typography>
                  </Box>
                  <Box>
                    <Typography variant="body2" color="text.secondary" gutterBottom>
                      Version
                    </Typography>
                    <Typography>{catalog.version || '-'}</Typography>
                  </Box>
                  <Button
                    type="submit"
                    variant="contained"
                    startIcon={<Save />}
                    disabled={saving}
                    sx={{ alignSelf: 'flex-start' }}
                  >
                    {saving ? 'Saving...' : 'Save Changes'}
                  </Button>
                </Box>
              </form>
            </CardContent>
          </Card>
        </Grid>

        {/* Lifecycle Status */}
        <Grid item xs={12} md={4}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>
                Lifecycle Status
              </Typography>
              {currentStatus && (
                <Chip
                  label={currentStatus}
                  sx={{
                    backgroundColor: LIFECYCLE_COLORS[currentStatus] + '20',
                    color: LIFECYCLE_COLORS[currentStatus],
                    fontWeight: 700,
                    fontSize: 13,
                    mb: 2,
                  }}
                />
              )}

              {validTransitions.length > 0 && (
                <>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                    Transition to:
                  </Typography>
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                    {validTransitions.map((status) => (
                      <Button
                        key={status}
                        size="small"
                        variant="outlined"
                        onClick={() => handleTransition(status)}
                        sx={{
                          borderColor: LIFECYCLE_COLORS[status],
                          color: LIFECYCLE_COLORS[status],
                          '&:hover': {
                            backgroundColor: LIFECYCLE_COLORS[status] + '14',
                            borderColor: LIFECYCLE_COLORS[status],
                          },
                        }}
                      >
                        {status}
                      </Button>
                    ))}
                  </Box>
                </>
              )}
            </CardContent>
          </Card>

          {/* Linked Categories */}
          <Card sx={{ mt: 2 }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>
                Linked Categories
              </Typography>
              {catalog.category && catalog.category.length > 0 ? (
                <List dense>
                  {catalog.category.map((cat) => (
                    <React.Fragment key={cat.id}>
                      <ListItem>
                        <ListItemText
                          primary={cat.name || cat.id}
                          secondary={`ID: ${cat.id}`}
                        />
                      </ListItem>
                      <Divider />
                    </React.Fragment>
                  ))}
                </List>
              ) : (
                <Typography color="text.secondary" variant="body2">
                  No categories linked
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default CatalogDetailPage;
