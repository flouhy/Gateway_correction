const { Eureka } = require('eureka-js-client');

const PORT = Number(process.env.PORT) || 8083;
const EUREKA_HOST = process.env.EUREKA_HOST || 'localhost';
const EUREKA_PORT = Number(process.env.EUREKA_PORT) || 8761;

const client = new Eureka({
    instance: {
        app: 'MEETING',
        instanceId: `meeting:${PORT}`,
        hostName: 'localhost',
        ipAddr: '127.0.0.1',
        port: { $: PORT, '@enabled': true },
        vipAddress: 'MEETING',
        statusPageUrl: `http://localhost:${PORT}/api/meetings/hello`,
        healthCheckUrl: `http://localhost:${PORT}/api/meetings/hello`,
        dataCenterInfo: {
            '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',
            name: 'MyOwn',
        },
    },
    eureka: {
        host: EUREKA_HOST,
        port: EUREKA_PORT,
        servicePath: '/eureka/apps/',
        maxRetries: 10,
        requestRetryDelay: 2000,
    },
});

function registerWithEureka() {
    client.start((error) => {
        console.log(error ? `Erreur Eureka : ${error}` : `MEETING enregistré dans Eureka (port ${PORT})`);
    });
}

function unregisterFromEureka(done) {
    client.stop(() => done && done());
}

module.exports = { registerWithEureka, unregisterFromEureka };