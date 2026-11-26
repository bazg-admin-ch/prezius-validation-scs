export interface ComplaintUpdateDto {
  immediateCompliance: boolean;
  contestedBatchCount: number;
  contestedPieceCount: number;
  description: string;
  complaintControlFeeHours: number;
}
