const app = require('./app');
const { registerWithEureka, unregisterFromEureka } = require('./config/eureka');

const PORT = process.env.PORT || 8083;

const server = app.listen(PORT, () => {
    console.log(`meeting microservice running on http://localhost:${PORT}`);
    console.log(`Swagger UI: http://localhost:${PORT}/swagger-ui`);
    registerWithEureka();
});

function shutdown() {
    unregisterFromEureka(() => {
        server.close(() => process.exit(0));
    });
}

process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);