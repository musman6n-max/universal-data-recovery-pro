import type { Plugin } from '@capacitor/core';

export interface RecoveryScannerPlugin extends Plugin {
  scanFiles(options?: {
    type?: 'image' | 'video' | 'audio' | 'all';
  }): Promise<{
    files: Array<{
      name: string;
      uri: string;
      mimeType: string;
      size: number;
      dateModified: number;
      isTrashed: boolean;
    }>;
    total: number;
  }>;
}
declare const RecoveryScanner: RecoveryScannerPlugin;
export default RecoveryScanner;
