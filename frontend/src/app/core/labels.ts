import { OrderStatus, TicketCategory, TicketStatus } from './models';

/** Textes français affichés pour les codes de l'API. */
export const ORDER_STATUS_LABELS: Record<OrderStatus, string> = {
  PENDING: 'En attente',
  CONFIRMED: 'Confirmée',
  PROCESSING: 'En préparation',
  SHIPPED: 'Expédiée',
  DELIVERED: 'Livrée',
  CANCELLED: 'Annulée',
};

export const TICKET_STATUS_LABELS: Record<TicketStatus, string> = {
  OPEN: 'Ouverte',
  IN_PROGRESS: 'En cours',
  WAITING_FOR_CUSTOMER: 'Réponse du client attendue',
  RESOLVED: 'Résolue',
  CLOSED: 'Fermée',
};

export const TICKET_CATEGORY_LABELS: Record<TicketCategory, string> = {
  ORDER: 'Commande',
  DELIVERY: 'Livraison',
  PRODUCT: 'Produit',
  ACCOUNT: 'Compte',
  OTHER: 'Autre',
};

export interface Option<T> {
  value: T;
  label: string;
}

/** Transforme une table de libellés en options de liste déroulante. */
export function toOptions<K extends string>(labels: Record<K, string>): Option<K>[] {
  return (Object.keys(labels) as K[]).map((value) => ({ value, label: labels[value] }));
}
