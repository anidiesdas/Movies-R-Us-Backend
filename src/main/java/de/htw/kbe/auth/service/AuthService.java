package de.htw.kbe.auth.service;

import de.htw.kbe.auth.dto.AuthLoginRequest;
import de.htw.kbe.auth.dto.AuthRegisterRequest;
import de.htw.kbe.auth.dto.AuthTokenResponse;
import de.htw.kbe.auth.dto.IssuedTokens;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.UnauthenticatedException;
import de.htw.kbe.user.dto.UserResponse;
import de.htw.kbe.user.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/**
 * Registrierung, Anmeldung, Erneuerung und Abmeldung.
 *
 * <p>Anmeldedaten prüft {@link UserService}; dieser Service kümmert sich nur um die Tokens.
 */
@ApplicationScoped
public class AuthService {

    private final UserService users;
    private final TokenService tokens;

    /**
     * Erstellt den Service.
     *
     * @param users  Konten
     * @param tokens Tokens
     */
    public AuthService(UserService users, TokenService tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    /**
     * Legt ein Konto an und meldet die Person direkt an.
     *
     * @param request E-Mail, Passwort und Nutzername
     * @return Tokens und Profil
     */
    @Transactional
    public AuthTokenResponse register(AuthRegisterRequest request) {
        UserResponse user = users.register(request.email(), request.password(), request.username(),
                request.firstName(), request.lastName(), request.birthDate());
        return toResponse(tokens.issue(user.id()), user);
    }

    /**
     * Meldet eine Person an.
     *
     * @param request E-Mail und Passwort
     * @return Tokens und Profil
     * @throws UnauthenticatedException bei falschen Daten oder gesperrtem Konto
     */
    public AuthTokenResponse login(AuthLoginRequest request) {
        UserResponse user = users.authenticate(request.email(), request.password());
        return toResponse(tokens.issue(user.id()), user);
    }

    /**
     * Erneuert die Sitzung mit einem Refresh-Token.
     *
     * @param refreshToken bisheriges Refresh-Token
     * @return neue Tokens und Profil
     * @throws UnauthenticatedException wenn das Token ungültig ist oder das Konto nicht mehr existiert
     */
    public AuthTokenResponse refresh(String refreshToken) {
        IssuedTokens issued = tokens.rotate(refreshToken);
        try {
            return toResponse(issued, users.getProfile(issued.userId()));
        } catch (ResourceNotFoundException e) {
            throw new UnauthenticatedException(TokenService.SESSION_EXPIRED, e);
        }
    }

    /**
     * Meldet ab: nur dieses Gerät oder alle Geräte. Alle Geräte nur mit einem Token, das noch gültig war, damit
     * ein altes, schon ersetztes Token niemanden überall abmelden kann.
     *
     * @param refreshToken Refresh-Token dieses Geräts
     * @param allDevices   {@code true}, um alle Sitzungen zu beenden
     */
    public void logout(String refreshToken, boolean allDevices) {
        long userId = tokens.revoke(refreshToken);
        if (allDevices && userId != TokenService.NO_SESSION) {
            tokens.revokeAll(userId);
        }
    }

    private static AuthTokenResponse toResponse(IssuedTokens issued, UserResponse user) {
        return new AuthTokenResponse(issued.accessToken(), issued.accessTokenExpiresAt(), issued.refreshToken(),
                issued.refreshTokenExpiresAt(), user);
    }
}
