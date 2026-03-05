import api from './api';
import type {
  MCPValidationRequest,
  MCPValidationResult,
  MCPSearchRequest,
  MCPSearchResult,
  MCPPriceSimulationRequest,
  SimulationResult,
  SemanticMetadata,
} from '../types/tmf620';

const MCP_BASE = '/api/mcp';

/** Validate a product bundle for compatibility and completeness */
export async function validateBundle(request: MCPValidationRequest): Promise<MCPValidationResult> {
  const { data } = await api.post<MCPValidationResult>(`${MCP_BASE}/validate-bundle`, request);
  return data;
}

/** Natural-language search across product offerings */
export async function searchOfferings(request: MCPSearchRequest): Promise<MCPSearchResult> {
  const { data } = await api.post<MCPSearchResult>(`${MCP_BASE}/search`, request);
  return data;
}

/** Simulate pricing for a set of offerings */
export async function simulatePrice(request: MCPPriceSimulationRequest): Promise<SimulationResult> {
  const { data } = await api.post<SimulationResult>(`${MCP_BASE}/simulate-price`, request);
  return data;
}

/** Get semantic metadata for an entity */
export async function getSemanticMetadata(
  entityType: string,
  entityId: string
): Promise<SemanticMetadata> {
  const { data } = await api.get<SemanticMetadata>(`${MCP_BASE}/metadata/${entityType}/${entityId}`);
  return data;
}

/** Update semantic metadata for an entity */
export async function updateSemanticMetadata(
  entityType: string,
  entityId: string,
  metadata: Partial<SemanticMetadata>
): Promise<SemanticMetadata> {
  const { data } = await api.put<SemanticMetadata>(
    `${MCP_BASE}/metadata/${entityType}/${entityId}`,
    metadata
  );
  return data;
}

/** Trigger AI enrichment for an entity */
export async function enrichEntity(
  entityType: string,
  entityId: string
): Promise<SemanticMetadata> {
  const { data } = await api.post<SemanticMetadata>(`${MCP_BASE}/enrich`, {
    entityType,
    entityId,
  });
  return data;
}

/** Ask the MCP agent a free-form question about the catalog */
export async function askAgent(question: string): Promise<{ answer: string; sources: string[] }> {
  const { data } = await api.post(`${MCP_BASE}/ask`, { question });
  return data;
}
