import { Subject } from 'rxjs';
import { LanguageService } from './language.service';

describe('LanguageService', () => {
  let service: LanguageService;
  let translateService: { use: jest.Mock; onLangChange: Subject<any> };

  beforeEach(() => {
    // Clear localStorage before each test
    localStorage.clear();
    translateService = {
      use: jest.fn(),
      onLangChange: new Subject<any>()
    };
    service = new LanguageService(translateService as any);
  });

  afterEach(() => {
    service.ngOnDestroy();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('uses default language "de" when no language in localStorage', () => {
    expect(translateService.use).toHaveBeenCalledWith('de');
  });

  it('uses stored language from localStorage', () => {
    localStorage.setItem('language', 'fr');
    translateService.use.mockClear();
    const service2 = new LanguageService(translateService as any);
    expect(translateService.use).toHaveBeenCalledWith('fr');
    service2.ngOnDestroy();
  });

  it('language$ emits the current language', done => {
    service.language$.subscribe(lang => {
      expect(lang).toBe('de');
      done();
    });
  });

  it('onLanguageChange updates language via translateService', () => {
    translateService.use.mockClear();
    service.onLanguageChange({ detail: 'it' });
    expect(translateService.use).toHaveBeenCalledWith('it');
    expect(localStorage.getItem('language')).toBe('it');
  });

  it('ngOnDestroy completes without error', () => {
    expect(() => service.ngOnDestroy()).not.toThrow();
  });
});
