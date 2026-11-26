import { isValidUuid } from './UuidUtils';

describe('isValidUuid', () => {
  it('returns true for a valid UUID v4', () => {
    expect(isValidUuid('550e8400-e29b-41d4-a716-446655440000')).toBe(true);
  });

  it('is case-insensitive (uppercase should also pass)', () => {
    expect(isValidUuid('550E8400-E29B-41D4-A716-446655440000')).toBe(true);
  });

  it('rejects strings that are not UUIDs', () => {
    expect(isValidUuid('not-a-uuid')).toBe(false);
    expect(isValidUuid('12345678-1234-1234-1234-1234567890')).toBe(false);
    expect(isValidUuid('550e8400e29b41d4a716446655440000')).toBe(false); // missing dashes
  });

  it('rejects wrong version (version must be 0–5 at 3rd segment start)', () => {
    // Version is at index 14 (0-based): should be 0–5 only
    expect(isValidUuid('550e8400-e29b-71d4-a716-446655440000')).toBe(false);
  });

  it('rejects invalid variant (must be 8,9,a,b at segment 4 start)', () => {
    // Variant is at index 19: should be 8,9,a,b only
    expect(isValidUuid('550e8400-e29b-41d4-c716-446655440000')).toBe(false);
  });
});
