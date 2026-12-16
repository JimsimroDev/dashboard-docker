/** Types mirroring the backend response DTOs exactly. */

export interface Container {
  id: string;
  name: string;
  image: string;
  status: string;
  ports: string[];
  networks: string[];
  createdAt: string;
}

export interface Image {
  id: string;
  name: string;
  tag: string;
  size: number;
  createdAt: string;
}

export interface LogEntry {
  timestamp: string;
  message: string;
}

export interface Network {
  id: string;
  name: string;
  driver: string;
  scope: string;
  containers: string[];
}

export interface Volume {
  name: string;
  driver: string;
  scope: string;
  containers: number;
}

/** Backend error envelope (ExceptionResponse). */
export interface ApiError {
  timestamp?: string;
  path?: string;
  error?: string;
  status?: number;
  message?: string;
  errors?: Record<string, string>;
}

/** Wrapper payloads (plural DTOs). */
export interface ContainersResponse {
  containers: Container[];
}
export interface ImagesResponse {
  images: Image[];
}
export interface NetworksResponse {
  networks: Network[];
}
export interface VolumesResponse {
  volumes: Volume[];
}
export interface LogEntriesResponse {
  entries: LogEntry[];
}
