package com.example.nbatickethub;

/** Preserve authored fixtures for the existing interaction/transaction regression suite.
 * RealScheduleInstrumentedTest deliberately does not install this rule. */
public final class LegacyScheduleRule extends org.junit.rules.ExternalResource {
    private java.util.TimeZone previous;
    @Override protected void before() {
        previous=java.util.TimeZone.getDefault();
        java.util.TimeZone.setDefault(com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM);
        com.example.nbatickethub.data.NbaScheduleRepository.fixtureForTests = com.example.nbatickethub.data.mock.MockMatchSchedule::games;
    }
    @Override protected void after() { com.example.nbatickethub.data.NbaScheduleRepository.fixtureForTests = null; java.util.TimeZone.setDefault(previous); }
}
