package com.mitas.ppnam.station4aa.domain.model

/**
 * Device configuration.
 *
 * ### Default broker: the Mitas site broker
 *
 * A freshly installed handheld connects to the site broker — `mqtt://10.50.50.1:1883`, plain TCP
 * (no WebSocket, no TLS) — as `Mitas`, without being configured by hand. Every field stays
 * editable in Settings, and a value saved there wins over these defaults. Be aware of what the
 * default credential trades away: it is an APK constant shipped to every device, readable by
 * anyone who unpacks the APK, so it is only as safe as the broker ACL behind it.
 *
 * The device id is deliberately NOT a setting any more: per the fleet MQTT base standard §2 it
 * is derived on-device (`scanner_` + hashed hardware id — see
 * [com.mitas.ppnam.station4aa.data.identity.DeviceIdentity]) and shown read-only in Settings →
 * Diagnostics for enrolment. The MQTT client identifier is likewise no longer configured here
 * (see MqttClientFactory — unique per connection, per base standard §2 rule 6).
 *
 * The collection topic is NOT a setting either: contract 5.0.0 made the collection an ordinary
 * request on this scanner's own subtree, so it is derived from the device id
 * (`MqttTopics.wasteCollectionRequest`) and shown read-only in Settings → Diagnostics. The
 * contract now requires exactly this — §17.45: "Settings exposes no topic to configure" — having
 * deleted its own Collection topic field in the same release.
 *
 * The password is never persisted in this form:
 * [com.mitas.ppnam.station4aa.data.security.SecureCredentialStore] holds the password
 * encrypted under an Android Keystore key; this field carries it in memory only, between being
 * read out of that store and being handed to the MQTT client.
 */
data class AppSettings(
    val mqttHost: String = "10.50.50.1",
    val mqttPort: Int = 1883,
    val mqttUseWebSocket: Boolean = false,
    val mqttUseTls: Boolean = false,
    val mqttUsername: String = "Mitas",
    val mqttPassword: String = "Mit@s007",
    /** Inactivity auto sign-out in minutes, 0 = never (Station 1's policy, audit static-05). */
    val autoSignOutMinutes: Int = AutoSignOut.DEFAULT_MINUTES,
) {
    /** True once this handheld has been provisioned with its own broker credential. */
    val hasBrokerCredential: Boolean
        get() = mqttUsername.isNotBlank() && mqttPassword.isNotBlank()
}
