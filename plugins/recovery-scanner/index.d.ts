
import type { PluginListenerHandle } from '@capacitor/core';

export interface ScanFile {
  name: string;
  uri: string;
  mimeType: string;
  size: number;
  dateModified: number;
  isTrashed: boolean;
}

export interface ScanOptions {
  type: 'all' | 'image' | 'video' | 'audio';
}

export interface RecoveryScannerPlugin {
  scanFiles(options: ScanOptions): Promise<{
    files: ScanFile[];
    total: number;
  }>;
}

declare const RecoveryScanner: RecoveryScannerPlugin;
export default RecoveryScanner;
