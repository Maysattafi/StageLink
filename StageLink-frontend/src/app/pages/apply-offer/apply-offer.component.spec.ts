import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ApplyOfferComponent } from './apply-offer.component';

describe('ApplyOfferComponent', () => {
  let component: ApplyOfferComponent;
  let fixture: ComponentFixture<ApplyOfferComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ApplyOfferComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ApplyOfferComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
