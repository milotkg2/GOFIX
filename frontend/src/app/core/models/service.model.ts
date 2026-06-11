export interface ServiceItem {
  id: number;
  name: string;
  description: string;
  price: number;
  imageUrl?: string | null;
  active: boolean;
}

export interface ServicePayload {
  name: string;
  description: string;
  price: number;
  imageUrl?: string | null;
  active?: boolean;
}
