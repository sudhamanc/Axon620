import { useState, useCallback, useMemo } from 'react';
import { LifecycleStatus, LIFECYCLE_TRANSITIONS } from '../types/tmf620';
import { lifecycleService } from '../services/catalogService';

interface UseLifecycleOptions {
  entityType: string;
  entityId: string;
  currentStatus: LifecycleStatus;
  onTransition?: (newStatus: LifecycleStatus) => void;
}

export function useLifecycle({ entityType, entityId, currentStatus, onTransition }: UseLifecycleOptions) {
  const [transitioning, setTransitioning] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const allowedTransitions = useMemo(
    () => LIFECYCLE_TRANSITIONS[currentStatus] || [],
    [currentStatus]
  );

  const canTransitionTo = useCallback(
    (target: LifecycleStatus) => allowedTransitions.includes(target),
    [allowedTransitions]
  );

  const transitionTo = useCallback(
    async (target: LifecycleStatus, reason?: string) => {
      if (!canTransitionTo(target)) {
        setError(`Cannot transition from "${currentStatus}" to "${target}"`);
        return false;
      }

      setTransitioning(true);
      setError(null);

      try {
        const result = await lifecycleService.transition(entityType, entityId, target, reason);
        if (result.success) {
          onTransition?.(target);
          return true;
        }
        setError('Transition failed');
        return false;
      } catch (err: unknown) {
        const message = err instanceof Error ? err.message : 'Transition failed';
        setError(message);
        return false;
      } finally {
        setTransitioning(false);
      }
    },
    [entityType, entityId, currentStatus, canTransitionTo, onTransition]
  );

  const scheduleTransition = useCallback(
    async (target: LifecycleStatus, scheduledDate: string) => {
      if (!canTransitionTo(target)) {
        setError(`Cannot schedule transition from "${currentStatus}" to "${target}"`);
        return false;
      }

      try {
        await lifecycleService.schedule(entityType, entityId, target, scheduledDate);
        return true;
      } catch (err: unknown) {
        const message = err instanceof Error ? err.message : 'Schedule failed';
        setError(message);
        return false;
      }
    },
    [entityType, entityId, currentStatus, canTransitionTo]
  );

  return {
    currentStatus,
    allowedTransitions,
    canTransitionTo,
    transitionTo,
    scheduleTransition,
    transitioning,
    error,
    clearError: () => setError(null),
  };
}
