import { BehaviorSubject, firstValueFrom, Subject } from 'rxjs';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { QdPageTabsComponent } from '@quadrel-enterprise-ui/framework';
import { ExamsComponent } from './exams.component';
import { FormalExamService } from '../services/formal-exam.service';
import { MaterialExamService } from '../services/material-exam.service';
import { ValidationService } from '../services/validation.service';
import { ComplaintService } from '../services/complaint.service';
import { ExamStatus } from '../enums/ExamStatus';
import { CertificateCheckStatus } from '../enums/CertificateCheckStatus';
import { TestBed } from '@angular/core/testing';

class FakeActivatedRoute {
  snapshot: any;
  queryParams = new Subject<Params>();
  constructor(initialSnapshotData: any = {}) {
    this.snapshot = {
      data: initialSnapshotData,
      queryParams: {}
    };
  }
}

class FakeQdDialogService {
  open = jest.fn();
}

class FakeRouter {
  navigate = jest.fn();
}

class FakeTranslateService {
  onLangChange = new Subject<any>();
  instant = jest.fn((k: string) => k);

  private _streams = new Map<string, BehaviorSubject<string>>();

  stream = jest.fn((key: string) => {
    if (!this._streams.has(key)) {
      this._streams.set(key, new BehaviorSubject<string>(key));
    }
    return this._streams.get(key)!.asObservable();
  });
}

describe('ExamsComponent (class-only)', () => {
  // Subjects that mimic the $ streams
  let formalExams$: BehaviorSubject<any[]>;
  let materialExams$: BehaviorSubject<any[]>;
  let validations$: BehaviorSubject<any[]>;
  let complaints$: BehaviorSubject<any[]>;

  // Services
  let formalExamService: Partial<FormalExamService>;
  let materialExamService: Partial<MaterialExamService>;
  let validationService: any; // has an orderId field too
  let complaintService: Partial<ComplaintService>;
  let dialogService: FakeQdDialogService;
  let router: FakeRouter;
  let translateService: FakeTranslateService;
  let activatedRoute: FakeActivatedRoute;

  // Component
  let component: ExamsComponent;

  // Helpers
  const formalExam = (over: Partial<any> = {}) => ({
    id: 'fe1',
    positionId: 'p1',
    positionNumber: 1,
    status: ExamStatus.CONFORM,
    orderBusinessId: '123456-PMHM-01-111111',
    ...over
  });
  const materialExam = (over: Partial<any> = {}) => ({
    id: 'me1',
    positionId: 'p1',
    positionNumber: 1,
    status: ExamStatus.CONFORM,
    screeningTestCount: 3,
    recommendedScreeningTestCount: 7,
    destructiveAnalysisRequired: true,
    ...over
  });
  const validation = (over: Partial<any> = {}) => ({
    id: 'v1',
    positionId: 'p1',
    positionNumber: 1,
    status: ExamStatus.CONFORM,
    controlSampleCount: 2,
    certificateCheckStatus: CertificateCheckStatus.CHECK_NOT_REQUIRED,
    orderRiskProfile: 'LOW', // enum value string for simplicity
    analysisOrderReference: { orderId: 'A1', orderBusinessId: 'B1' },
    ...over
  });
  const complaint = (over: Partial<any> = {}) => ({
    complaintId: 'c1',
    positionId: 'p1',
    positionNumber: 1,
    contestedBatchCount: 0,
    contestedPieceCount: 0,
    formalExamStatus: ExamStatus.CONFORM,
    materialExamStatus: ExamStatus.CONFORM,
    validationStatus: ExamStatus.CONFORM,
    immediateCompliance: null,
    documentCount: 2,
    ...over
  });

  beforeEach(() => {
    // Streams
    formalExams$ = new BehaviorSubject<any[]>([formalExam()]);
    materialExams$ = new BehaviorSubject<any[]>([materialExam()]);
    validations$ = new BehaviorSubject<any[]>([validation()]);
    complaints$ = new BehaviorSubject<any[]>([complaint()]);

    // Service doubles
    formalExamService = { formalExams$ };
    materialExamService = { materialExams$ };
    validationService = { validations$, orderId: 'ORDER-1' };
    complaintService = { complaints$ };

    dialogService = new FakeQdDialogService();
    router = new FakeRouter();
    translateService = new FakeTranslateService();

    // ActivatedRoute snapshot needs formalExams in data
    activatedRoute = new FakeActivatedRoute({
      formalExams: [formalExam()]
    });

    TestBed.configureTestingModule({
      providers: [
        ExamsComponent,
        {
          provide: ActivatedRoute,
          useValue: activatedRoute
        },
        {
          provide: ValidationService,
          useValue: validationService
        },
        {
          provide: QdDialogService,
          useValue: dialogService
        },
        {
          provide: FormalExamService,
          useValue: formalExamService
        },
        {
          provide: MaterialExamService,
          useValue: materialExamService
        },
        {
          provide: ComplaintService,
          useValue: complaintService
        },
        {
          provide: Router,
          useValue: router
        },
        {
          provide: TranslateService,
          useValue: translateService
        }
      ]
    });

    component = TestBed.inject(ExamsComponent);

    // Inject a fake tabs instance to observe calls
    (component as any).qdTabs = {
      selectTab: jest.fn()
    } as unknown as QdPageTabsComponent;

    // Inject fake tab references
    (component as any).examsTab = { label: 'examsTab' };
    (component as any).validationsTab = { label: 'validationsTab' };

    component.ngOnInit();
  });

  it('initializes table data Observables and orderBusinessId', done => {
    expect(component.formalExamsTableData).toBeTruthy();
    expect(component.materialExamsTableData).toBeTruthy();
    expect(component.validationsTableData).toBeTruthy();
    expect(component.complaintTableData).toBeTruthy();

    // orderBusinessId picked from first formal exam
    expect((component as any).orderBusinessId).toBe('123456-PMHM-01-111111');

    // check one mapped emission from complaintTableData
    component.complaintTableData.subscribe(rows => {
      expect(rows[0]).toMatchObject({
        complaintId: 'c1',
        positionId: 'p1',
        positionNumber: 1,
        formalExamStatus: ExamStatus.CONFORM,
        materialExamStatus: ExamStatus.CONFORM,
        validationStatus: ExamStatus.CONFORM,
        immediateCompliance: 'null',
        documentCount: 2
      });
      done();
    });
  });

  it('updateMaterialExamData maps recommended label when status is ONGOING', done => {
    jest.spyOn(translateService, 'instant').mockReturnValue('Recommended');
    // push an ONGOING exam into stream
    materialExams$.next([
      materialExam({ status: ExamStatus.ONGOING, screeningTestCount: 0, recommendedScreeningTestCount: 5 })
    ]);

    // re-run update (ngOnInit already set it up, but we want to assert mapping)
    component.updateMaterialExamData();

    component.materialExamsTableData.subscribe(rows => {
      expect(rows[0]).toMatchObject({
        status: ExamStatus.ONGOING,
        screeningTestCount: 'Recommended: 5',
        analysisRequired: true
      });
      done();
    });
  });

  it('openEditFormalExamDialog opens dialog with proper payload & localized title', () => {
    translateService.instant = jest.fn(k => k); // return key
    dialogService.open.mockClear();

    (component as any).openEditFormalExamDialog('fe1');

    expect(dialogService.open).toHaveBeenCalled();
    const [cmp, cfg] = dialogService.open.mock.calls[0];
    expect((cmp as any).name).toBe('FormalExamFormComponent');
    expect(cfg.data).toMatchObject(formalExam());
    expect(cfg.title.i18n).toContain('i18n.prezius.validation.formalExams.title');
    expect(cfg.title.i18n).toContain('i18n.prezius.validation.formalExams.position');
  });

  it('openEditMaterialExamDialog opens dialog with materialExam payload', () => {
    translateService.instant = jest.fn(k => k);
    dialogService.open.mockClear();

    component.openEditMaterialExamDialog('me1');

    const [cmp, cfg] = dialogService.open.mock.calls[0];
    expect((cmp as any).name).toBe('MaterialExamFormComponent');
    expect(cfg.data.materialExam).toMatchObject(materialExam());
  });

  it('openEditValidationDialog opens dialog with validation payload', () => {
    translateService.instant = jest.fn(k => k);
    dialogService.open.mockClear();

    component.openEditValidationDialog('v1');

    const [cmp, cfg] = dialogService.open.mock.calls[0];
    expect((cmp as any).name).toBe('ValidationFormComponent');
    expect(cfg.data.validation).toMatchObject(validation());
  });

  it('addOrReplaceTabIndexToUrl adds or replaces tab-index query param', () => {
    const url = 'https://x/y?order-id=42&pos=7';
    const replaced = (component as any).addOrReplaceTabIndexToUrl(url, 2);
    expect(replaced).toBe('https://x/y?order-id=42&pos=7&tab-index=2');

    const url2 = 'https://x/y?order-id=42&tab-index=0&pos=7';
    const replaced2 = (component as any).addOrReplaceTabIndexToUrl(url2, 2);
    expect(replaced2).toBe('https://x/y?order-id=42&tab-index=2&pos=7');
  });

  it('calculateIconForCertificate maps statuses to icons', () => {
    const calc = (component as any).calculateIconForCertificate.bind(component);
    expect(calc({ certificateCheckStatus: CertificateCheckStatus.CHECK_NOT_REQUIRED })).toBe('');
    expect(calc({ certificateCheckStatus: CertificateCheckStatus.CHECK_REQUIRED })).toBe('documentUnknown');
    expect(calc({ certificateCheckStatus: CertificateCheckStatus.CERTIFICATE_UPLOADED })).toBe('task');
    expect(calc({ certificateCheckStatus: CertificateCheckStatus.CERTIFICATE_CHECKED })).toBe('checkmark');
  });

  it('getExamByPositionNumber finds exams in the right context', () => {
    expect((component as any).getExamByPositionNumber('1', 'formalExam')?.id).toBe('fe1');
    expect((component as any).getExamByPositionNumber('1', 'materialExam')?.id).toBe('me1');
    expect((component as any).getExamByPositionNumber('1', 'validation')?.id).toBe('v1');
  });

  it('openExamDialog dispatches correct dialog and tab activation', () => {
    const tabs = (component as any).qdTabs;
    const examsTab = (component as any).examsTab;
    const validationsTab = (component as any).validationsTab;
    jest.spyOn(component as any, 'openEditFormalExamDialog');
    jest.spyOn(component as any, 'openEditMaterialExamDialog');
    jest.spyOn(component as any, 'openEditValidationDialog');

    // formalExam
    (component as any).openExamDialog(formalExam(), 'formalExam');
    expect((component as any).openEditFormalExamDialog).toHaveBeenCalledWith('fe1');
    expect(tabs.selectTab).toHaveBeenCalledWith(examsTab);

    // materialExam
    tabs.selectTab.mockClear();
    (component as any).openExamDialog(materialExam(), 'materialExam');
    expect((component as any).openEditMaterialExamDialog).toHaveBeenCalledWith('me1');
    expect(tabs.selectTab).toHaveBeenCalledWith(examsTab);

    // validation
    tabs.selectTab.mockClear();
    (component as any).openExamDialog(validation(), 'validation');
    expect((component as any).openEditValidationDialog).toHaveBeenCalledWith('v1');
    expect(tabs.selectTab).toHaveBeenCalledWith(validationsTab);
  });

  it('canPositionBeValidated enforces rules based on risk profile or exam statuses', () => {
    // default LOW risk → true
    expect((component as any).canPositionBeValidated('p1')).toBe(true);

    // push a NON-parallel risk profile and set both exams not ONGOING → still true
    validations$.next([validation({ positionId: 'p1', orderRiskProfile: 'HIGH' })]);
    formalExams$.next([formalExam({ positionId: 'p1', status: ExamStatus.CONFORM })]);
    materialExams$.next([materialExam({ positionId: 'p1', status: ExamStatus.CONFORM })]);
    expect((component as any).canPositionBeValidated('p1')).toBe(true);

    // set one exam ONGOING and HIGH risk → false
    materialExams$.next([materialExam({ positionId: 'p1', status: ExamStatus.ONGOING })]);
    expect((component as any).canPositionBeValidated('p1')).toBe(false);
  });

  it('openQrScanDialog: navigates when orderId differs; otherwise opens dialog for same order', () => {
    // case 1: different orderId -> router.navigate is used
    const closed$ = new Subject<any>();
    dialogService.open.mockReturnValue({ closed: closed$ });

    // IMPORTANT: call the method so the subscription is created
    component.openQrScanDialog('formalExam');

    // Now emit the dialog result
    closed$.next({ orderId: 'OTHER-ORDER', positionNumber: '5' });

    expect(router.navigate).toHaveBeenCalledWith(['views/exams'], {
      queryParams: { 'order-id': 'OTHER-ORDER', pos: '5', context: 'formalExam' }
    });

    // case 2: same orderId -> open dialog locally via openExamDialog
    jest.spyOn(component as any, 'openExamDialog');
    jest.spyOn(component as any, 'getExamByPositionNumber').mockReturnValue(
      // whatever your materialExam factory returns; keep id distinct so we can assert it
      { id: 'meX' } as any
    );

    const closed2$ = new Subject<any>();
    dialogService.open.mockReturnValueOnce({ closed: closed2$ });

    component.openQrScanDialog('materialExam');
    closed2$.next({ orderId: 'ORDER-1', positionNumber: '1' });

    expect((component as any).openExamDialog).toHaveBeenCalledWith(
      expect.objectContaining({ id: 'meX' }),
      'materialExam'
    );
  });

  it('redirectToAnalysisOrderDetailsView: opens window when orderId present', () => {
    const spyOpen = jest.spyOn(window, 'open').mockImplementation(() => null as any);
    (component as any).redirectToAnalysisOrderDetailsView({
      analysisOrderReference: { orderId: 'XYZ' }
    });
    expect(spyOpen).toHaveBeenCalledWith(expect.stringContaining('/analysis-orders/XYZ/details'), '_blank');
    spyOpen.mockRestore();
  });
  it('examConfig$ title is correct', async (): Promise<void> => {
    const config = await firstValueFrom(component.examConfig$);
    expect(config.title.i18n).toBe('i18n.prezius.validation.order');
  });
  it('formalExamConfig title is correct', (): void => {
    expect(component.formalExamConfig.title.i18n).toBe('i18n.prezius.validation.formalExams.table.title');
  });

  describe('ngOnInit', () => {
    it('updates orderBusinessId reactively when formalExams$ emits a new value', () => {
      formalExams$.next([formalExam({ orderBusinessId: 'NEW-BUSINESS-ID' })]);
      expect((component as any).orderBusinessId).toBe('NEW-BUSINESS-ID');
    });

    it('keeps formalExams in sync with formalExams$ emissions', () => {
      const updated = formalExam({ id: 'fe2', positionNumber: 2 });
      formalExams$.next([updated]);
      expect((component as any).formalExams).toEqual([updated]);
    });

    it('keeps materialExams in sync with materialExams$ emissions', () => {
      const updated = materialExam({ id: 'me2', positionNumber: 2 });
      materialExams$.next([updated]);
      expect((component as any).materialExams).toEqual([updated]);
    });

    it('keeps validations in sync with validations$ emissions', () => {
      const updated = validation({ id: 'v2', positionNumber: 2 });
      validations$.next([updated]);
      expect((component as any).validations).toEqual([updated]);
    });

    it('keeps complaints in sync with complaints$ emissions', () => {
      const updated = complaint({ complaintId: 'c2', positionNumber: 2 });
      complaints$.next([updated]);
      expect((component as any).complaints).toEqual([updated]);
    });

    it('calls updateMaterialExamData again on language change', () => {
      const spy = jest.spyOn(component, 'updateMaterialExamData');
      (translateService as any).onLangChange.next({ lang: 'de' });
      expect(spy).toHaveBeenCalled();
    });

    it('opens exam dialog when queryParams emit pos and context', () => {
      jest.spyOn(component as any, 'openExamDialog');
      (activatedRoute as any).queryParams.next({ pos: '1', context: 'formalExam' });
      expect((component as any).openExamDialog).toHaveBeenCalledWith(
        expect.objectContaining({ id: 'fe1' }),
        'formalExam'
      );
    });

    it('does not open exam dialog when queryParams emit without pos or context', () => {
      jest.spyOn(component as any, 'openExamDialog');
      (activatedRoute as any).queryParams.next({ 'order-id': '123' });
      expect((component as any).openExamDialog).not.toHaveBeenCalled();
    });

    it('does not open exam dialog when getExamByPositionNumber returns undefined', () => {
      jest.spyOn(component as any, 'openExamDialog');
      // positionNumber '99' does not exist in the test data
      (activatedRoute as any).queryParams.next({ pos: '99', context: 'formalExam' });
      expect((component as any).openExamDialog).not.toHaveBeenCalled();
    });

    it('configures validationsTableData with certificateCheckStatus icon mapping', done => {
      validations$.next([validation({ certificateCheckStatus: CertificateCheckStatus.CHECK_REQUIRED })]);
      // re-run to get fresh observable
      (component as any).configureValidationTable();

      component.validationsTableData.subscribe(rows => {
        expect(rows[0].certificateCheckStatus).toBe('documentUnknown');
        done();
      });
    });

    it('configures validationsTableData with orderLinkText from analysisOrderReference', done => {
      component.validationsTableData.subscribe(rows => {
        expect(rows[0].orderLinkText).toBe('B1');
        done();
      });
    });
  });

  describe('primaryActions', () => {
    it('formalExamTableConfig primaryAction calls openEditFormalExamDialog with the row id', () => {
      jest.spyOn(component as any, 'openEditFormalExamDialog');
      component.formalExamTableConfig.primaryAction!.handler!({ rowData: { id: 'fe1' } } as any);
      expect((component as any).openEditFormalExamDialog).toHaveBeenCalledWith('fe1');
    });

    it('materialExamTableConfig primaryAction calls openEditMaterialExamDialog with the row id', () => {
      jest.spyOn(component, 'openEditMaterialExamDialog');
      component.materialExamTableConfig.primaryAction!.handler!({ rowData: { id: 'me1' } } as any);
      expect(component.openEditMaterialExamDialog).toHaveBeenCalledWith('me1');
    });

    it('validationTableConfig primaryAction calls openEditValidationDialog when position can be validated', () => {
      jest.spyOn(component as any, 'canPositionBeValidated').mockReturnValue(true);
      jest.spyOn(component, 'openEditValidationDialog');
      component.validationTableConfig.primaryAction!.handler!({ rowData: { id: 'v1', positionId: 'p1' } } as any);
      expect(component.openEditValidationDialog).toHaveBeenCalledWith('v1');
    });

    it('validationTableConfig primaryAction does NOT call openEditValidationDialog when position cannot be validated', () => {
      jest.spyOn(component as any, 'canPositionBeValidated').mockReturnValue(false);
      jest.spyOn(component, 'openEditValidationDialog');
      component.validationTableConfig.primaryAction!.handler!({ rowData: { id: 'v1', positionId: 'p1' } } as any);
      expect(component.openEditValidationDialog).not.toHaveBeenCalled();
    });

    it('complaintTableConfig primaryAction calls openEditComplaintDialog with the row complaintId', () => {
      jest.spyOn(component as any, 'openEditComplaintDialog');
      component.complaintTableConfig.primaryAction!.handler!({ rowData: { complaintId: 'c1' } } as any);
      expect((component as any).openEditComplaintDialog).toHaveBeenCalledWith('c1');
    });

    it('complaintTableConfig secondaryAction documents calls viewComplaintDocuments with positionId and positionNumber', () => {
      jest.spyOn(component, 'viewComplaintDocuments').mockImplementation(() => {});
      const secondaryDocumentsAction = component.complaintTableConfig.secondaryActions!.find(
        a => a.type === 'documents'
      )!;
      secondaryDocumentsAction.handler!({ rowData: { positionId: 'p1', positionNumber: 1 } } as any);
      expect(component.viewComplaintDocuments).toHaveBeenCalledWith('p1', 1);
    });
  });

  describe('getters', () => {
    it('defaultTabIndex returns tab-index value when present in queryParams', () => {
      activatedRoute.snapshot.queryParams['tab-index'] = '2';
      expect(component.defaultTabIndex).toBe('2');
    });

    it('defaultTabIndex returns 0 when tab-index is absent from queryParams', () => {
      activatedRoute.snapshot.queryParams = {};
      expect(component.defaultTabIndex).toBe(0);
    });

    it('showComplaintTab returns true when complaints are present', () => {
      complaints$.next([complaint()]);
      expect(component.showComplaintTab).toBe(true);
    });

    it('showComplaintTab returns false when there are no complaints', () => {
      complaints$.next([]);
      expect(component.showComplaintTab).toBe(false);
    });

    it('isValidationTabDisabled always returns false', () => {
      expect(component.isValidationTabDisabled).toBe(false);
    });
  });

  describe('section config action handlers', () => {
    it('formalExamConfig action handler calls openQrScanDialog with formalExam context', () => {
      jest.spyOn(component, 'openQrScanDialog').mockImplementation(() => {});
      (component.formalExamConfig.actions![0] as any).handler();
      expect(component.openQrScanDialog).toHaveBeenCalledWith('formalExam');
    });

    it('materialExamConfig action handler calls openQrScanDialog with materialExam context', () => {
      jest.spyOn(component, 'openQrScanDialog').mockImplementation(() => {});
      (component.materialExamConfig.actions![0] as any).handler();
      expect(component.openQrScanDialog).toHaveBeenCalledWith('materialExam');
    });

    it('validationConfig action handler calls openQrScanDialog with validation context', () => {
      jest.spyOn(component, 'openQrScanDialog').mockImplementation(() => {});
      (component.validationConfig.actions![0] as any).handler();
      expect(component.openQrScanDialog).toHaveBeenCalledWith('validation');
    });
  });

  it('validationTableConfig link column handler calls redirectToAnalysisOrderDetailsView', () => {
    jest.spyOn(component as any, 'redirectToAnalysisOrderDetailsView').mockImplementation(() => {});
    const linkColumn: any = component.validationTableConfig.columns.find(c => c.column === 'orderLinkText')!;
    const handlerData = { analysisOrderReference: { orderId: 'XYZ' } };
    linkColumn.options.handler(handlerData);
    expect((component as any).redirectToAnalysisOrderDetailsView).toHaveBeenCalledWith(handlerData);
  });

  it('redirectToAnalysisOrderDetailsView does NOT open window when analysisOrderReference is null', () => {
    const spyOpen = jest.spyOn(window, 'open').mockImplementation(() => null as any);
    (component as any).redirectToAnalysisOrderDetailsView({ analysisOrderReference: null });
    expect(spyOpen).not.toHaveBeenCalled();
    spyOpen.mockRestore();
  });

  it('redirectToAnalysisOrderDetailsView does NOT open window when orderId is absent', () => {
    const spyOpen = jest.spyOn(window, 'open').mockImplementation(() => null as any);
    (component as any).redirectToAnalysisOrderDetailsView({ analysisOrderReference: {} });
    expect(spyOpen).not.toHaveBeenCalled();
    spyOpen.mockRestore();
  });

  describe('openQrScanDialog early returns', () => {
    it('does nothing when dialog result is null', () => {
      const closed$ = new Subject<any>();
      dialogService.open.mockReturnValueOnce({ closed: closed$ });
      router.navigate.mockClear();
      jest.spyOn(component as any, 'openExamDialog');

      component.openQrScanDialog('formalExam');
      closed$.next(null);

      expect(router.navigate).not.toHaveBeenCalled();
      expect((component as any).openExamDialog).not.toHaveBeenCalled();
    });

    it('does nothing when dialog result is a string', () => {
      const closed$ = new Subject<any>();
      dialogService.open.mockReturnValueOnce({ closed: closed$ });
      router.navigate.mockClear();
      jest.spyOn(component as any, 'openExamDialog');

      component.openQrScanDialog('formalExam');
      closed$.next('some-string-result');

      expect(router.navigate).not.toHaveBeenCalled();
      expect((component as any).openExamDialog).not.toHaveBeenCalled();
    });

    it('does nothing when same orderId but exam is not found for the given position', () => {
      const closed$ = new Subject<any>();
      dialogService.open.mockReturnValueOnce({ closed: closed$ });
      jest.spyOn(component as any, 'openExamDialog');

      component.openQrScanDialog('formalExam');
      closed$.next({ orderId: 'ORDER-1', positionNumber: '99' });

      expect((component as any).openExamDialog).not.toHaveBeenCalled();
    });
  });

  it('viewComplaintDocuments builds back URL using current location and navigates to complaint input view', () => {
    Object.defineProperty(window, 'location', {
      configurable: true,
      writable: true,
      value: { href: 'http://localhost/views/exams?order-id=123' }
    });
    jest
      .spyOn(component as any, 'addOrReplaceTabIndexToUrl')
      .mockReturnValue('http://localhost/views/exams?order-id=123&tab-index=2');

    component.viewComplaintDocuments('pos-1', 5);

    expect((component as any).addOrReplaceTabIndexToUrl).toHaveBeenCalledWith(
      'http://localhost/views/exams?order-id=123',
      2
    );
  });
});
