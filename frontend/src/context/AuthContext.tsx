import { createContext, useContext } from "react";

// Uygulamanın desteklediği sabit kullanıcı rolleri.
// Backend login response'undaki rol bu değerlerden biri olmalıdır.
export type AuthRole = "PERSONEL" | "YONETICI" | "HR" | "ADMIN";

// React tarafında oturum açmış kullanıcı için saklanan bilgiler.
// Parola veya token bu nesnenin içinde tutulmaz.
export type AuthUser = {
    ad: string;
    soyad: string;
    rol: AuthRole;
};

// Giriş formunun AuthContext'e gönderdiği bilgiler.
export type SignInCredentials = {
    kullaniciAdi: string;
    parola: string;
};

// AuthContext'i kullanan component'lara sunulacak değer ve fonksiyonlar.
type AuthContextValue = {
    kullanici: AuthUser | null;
    isAuthenticated: boolean;
    signIn: (credentials: SignInCredentials) => Promise<AuthUser>;
    signOut: () => Promise<void>;
    clearSession: () => void;
};

// Başlangıçta undefined kullanıyoruz.
// Böylece useAuth yanlışlıkla AuthProvider dışında kullanılırsa bunu anlayabiliriz.
export const AuthContext = createContext<AuthContextValue | undefined>(undefined);

// Component'ların AuthContext'e güvenli ve kısa şekilde erişmesini sağlayan hook.
export function useAuth() {
    const context = useContext(AuthContext);

    // Hook, AuthProvider dışında kullanılırsa geliştirme sırasında açık hata verir.
    if (!context) {
        throw new Error("useAuth yalnız AuthProvider içinde kullanılabilir.");
    }

    return context;
}
