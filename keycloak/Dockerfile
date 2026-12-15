FROM quay.io/keycloak/keycloak:26.8.2

ENV KC_DB=postgres

RUN /opt/keycloak/bin/kc.sh build

COPY --chown=1000:0 \
    realm/logisticsflow-realm.json \
    /opt/keycloak/data/import/logisticsflow-realm.json

EXPOSE 8080

CMD ["start", "--optimized", "--import-realm"]