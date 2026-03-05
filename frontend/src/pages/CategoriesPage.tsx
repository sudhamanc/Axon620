import React, { useEffect, useState } from 'react';
import {
  Box,
  Typography,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Chip,
  MenuItem,
} from '@mui/material';
import { Add } from '@mui/icons-material';
import { useForm, Controller } from 'react-hook-form';
import EntityTable, { Column } from '../components/EntityTable';
import { useAppDispatch, useAppSelector } from '../store/store';
import { fetchCategories } from '../store/catalogSlice';
import { categoryService } from '../services/catalogService';
import type { Category, LifecycleStatus } from '../types/tmf620';
import { LIFECYCLE_COLORS } from '../types/tmf620';

interface CategoryFormData {
  name: string;
  description: string;
  parentId: string;
}

const CategoriesPage: React.FC = () => {
  const dispatch = useAppDispatch();
  const { categories, loading } = useAppSelector((s) => s.catalog);
  const [dialogOpen, setDialogOpen] = useState(false);

  const { control, handleSubmit, reset } = useForm<CategoryFormData>({
    defaultValues: { name: '', description: '', parentId: '' },
  });

  useEffect(() => {
    dispatch(fetchCategories());
  }, [dispatch]);

  const handleCreate = async (data: CategoryFormData) => {
    await categoryService.create({
      name: data.name,
      description: data.description,
      parentId: data.parentId || undefined,
      isRoot: !data.parentId,
    } as Omit<Category, 'id'>);
    setDialogOpen(false);
    reset();
    dispatch(fetchCategories());
  };

  // Build a lookup for parent names
  const parentNameMap = categories.reduce<Record<string, string>>((acc, cat) => {
    acc[cat.id] = cat.name;
    return acc;
  }, {});

  const columns: Column<Category>[] = [
    {
      id: 'name',
      label: 'Name',
      accessor: (row) => row.name,
      sortAccessor: (row) => row.name,
    },
    {
      id: 'parent',
      label: 'Parent Category',
      accessor: (row) =>
        row.parentId ? (
          <Chip
            label={parentNameMap[row.parentId] || row.parentId}
            size="small"
            variant="outlined"
          />
        ) : (
          <Chip label="Root" size="small" color="primary" variant="outlined" />
        ),
      sortAccessor: (row) => (row.parentId ? parentNameMap[row.parentId] || '' : ''),
    },
    {
      id: 'subCategories',
      label: 'Sub-Categories',
      accessor: (row) => (row.subCategory ? row.subCategory.length : 0),
      sortAccessor: (row) => (row.subCategory ? row.subCategory.length : 0),
      align: 'center',
    },
    {
      id: 'lifecycleStatus',
      label: 'Status',
      accessor: (row) =>
        row.lifecycleStatus ? (
          <Chip
            label={row.lifecycleStatus}
            size="small"
            sx={{
              backgroundColor: LIFECYCLE_COLORS[row.lifecycleStatus as LifecycleStatus] + '20',
              color: LIFECYCLE_COLORS[row.lifecycleStatus as LifecycleStatus],
              fontWeight: 600,
              fontSize: 11,
            }}
          />
        ) : (
          '-'
        ),
      sortAccessor: (row) => row.lifecycleStatus || '',
    },
    {
      id: 'lastUpdate',
      label: 'Last Updated',
      accessor: (row) =>
        row.lastUpdate ? new Date(row.lastUpdate).toLocaleDateString() : '-',
      sortAccessor: (row) => row.lastUpdate || '',
    },
  ];

  return (
    <Box>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3, gap: 2 }}>
        <Typography variant="h5" fontWeight={700} sx={{ flex: 1 }}>
          Categories
        </Typography>
        <Button variant="contained" startIcon={<Add />} onClick={() => setDialogOpen(true)}>
          Create Category
        </Button>
      </Box>

      <EntityTable
        title="Categories"
        columns={columns}
        data={categories}
        loading={loading['categories']}
        getRowId={(row) => row.id}
        onRefresh={() => dispatch(fetchCategories())}
      />

      {/* Create Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <form onSubmit={handleSubmit(handleCreate)}>
          <DialogTitle>Create Category</DialogTitle>
          <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 2 }}>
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
                  margin="dense"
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
                  margin="dense"
                />
              )}
            />
            <Controller
              name="parentId"
              control={control}
              render={({ field }) => (
                <TextField
                  {...field}
                  label="Parent Category"
                  fullWidth
                  select
                  margin="dense"
                >
                  <MenuItem value="">
                    <em>None (Root Category)</em>
                  </MenuItem>
                  {categories.map((cat) => (
                    <MenuItem key={cat.id} value={cat.id}>
                      {cat.name}
                    </MenuItem>
                  ))}
                </TextField>
              )}
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained">
              Create
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};

export default CategoriesPage;
