import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Type } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { appConfig } from '../app/app.config';
import { AuthService } from '../app/core/auth.service';
import { Role } from '../app/core/models';
import { authResponse } from './fixtures';

/** Même configuration que l'application, mais avec un faux serveur HTTP et sans routes. */
export function setup(): HttpTestingController {
  sessionStorage.clear();
  TestBed.configureTestingModule({
    providers: [...appConfig.providers, provideRouter([]), provideHttpClientTesting()],
  });
  return TestBed.inject(HttpTestingController);
}

export function loginAs(role: Role, expiresInSeconds?: number): void {
  TestBed.inject(AuthService).login('sara@test.ma', 'motdepasse1').subscribe();
  TestBed.inject(HttpTestingController).expectOne('/api/auth/login').flush(authResponse(role, expiresInSeconds));
}

export async function render<T>(component: Type<T>, inputs: Record<string, unknown> = {}): Promise<ComponentFixture<T>> {
  const fixture = TestBed.createComponent(component);
  Object.entries(inputs).forEach(([name, value]) => fixture.componentRef.setInput(name, value));
  await fixture.whenStable();
  return fixture;
}

export function text(fixture: ComponentFixture<unknown>): string {
  return (fixture.nativeElement as HTMLElement).textContent!.replace(/\s+/g, ' ');
}

export function type(fixture: ComponentFixture<unknown>, inputs: string[]): void {
  const fields = (fixture.nativeElement as HTMLElement).querySelectorAll('input');
  inputs.forEach((value, index) => {
    fields[index].value = value;
    fields[index].dispatchEvent(new Event('input'));
  });
}

export function click(fixture: ComponentFixture<unknown>, label: string): void {
  const buttons = [...(fixture.nativeElement as HTMLElement).querySelectorAll('button')];
  const button = buttons.find((item) => (item.getAttribute('aria-label') ?? item.textContent!).trim() === label);
  if (!button) throw new Error(`Bouton « ${label} » introuvable`);
  button.click();
}
