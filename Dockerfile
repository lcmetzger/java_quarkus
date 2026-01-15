# ETAPA 1: Compilação nativa com Mandrel (GraalVM)
FROM quay.io/quarkus/ubi-quarkus-mandrel-builder-image:jdk-17 AS build
WORKDIR /build

# Copiar arquivos para cache de dependências
COPY pom.xml .
COPY src ./src

USER root
# Garantir que o Maven esteja instalado e no PATH
RUN microdnf install -y wget tar gzip && \
    wget -q https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz && \
    tar -xzf apache-maven-3.9.6-bin.tar.gz -C /opt && \
    ln -s /opt/apache-maven-3.9.6/bin/mvn /usr/bin/mvn && \
    rm apache-maven-3.9.6-bin.tar.gz

# Compilação nativa com correções cruciais:
# 1. Aumentamos Xmx para 4g (pico observado foi 3.17GB)
# 2. Forçamos a inicialização em tempo de execução das classes do Netty que causaram o erro
# 3. Escapamos vírgulas internas para o Quarkus não dividir os args
RUN mvn clean package -Pnative \
    -DskipTests \
    -Dquarkus.native.add-all-charsets=false \
    -Dquarkus.native.native-image-xmx=6g \
    -Dquarkus.native.additional-build-args='--initialize-at-run-time=io.netty.handler.ssl.JdkSslServerContext\,io.netty.buffer.AbstractReferenceCountedByteBuf\,io.netty.buffer.PooledByteBufAllocator\,io.netty.buffer.ByteBufUtil\,io.netty.buffer.UnpooledUnsafeHeapByteBuf\,io.netty.buffer.UnpooledDirectByteBuf\,io.netty.buffer.UnpooledUnsafeDirectByteBuf\,io.netty.buffer.UnpooledHeapByteBuf\,io.netty.buffer.UnpooledByteBufAllocator$InstrumentedUnpooledUnsafeDirectByteBuf\,io.netty.buffer.UnpooledByteBufAllocator$InstrumentedUnpooledUnsafeHeapByteBuf,--rerun-class-initialization-at-runtime=io.netty.buffer.UnpooledByteBufAllocator,--trace-class-initialization=io.netty.buffer.UnpooledByteBufAllocator$InstrumentedUnpooledUnsafeHeapByteBuf\,io.netty.buffer.PooledByteBufAllocator\,io.netty.buffer.UnpooledHeapByteBuf\,io.netty.buffer.UnpooledUnsafeDirectByteBuf\,io.netty.buffer.AbstractReferenceCountedByteBuf\,io.netty.buffer.UnpooledDirectByteBuf\,io.netty.buffer.ByteBufUtil\,io.netty.buffer.UnpooledUnsafeHeapByteBuf\,io.netty.buffer.UnpooledByteBufAllocator\,io.netty.buffer.UnpooledByteBufAllocator$InstrumentedUnpooledUnsafeDirectByteBuf,-H:DeadlockWatchdogInterval=60'

# ETAPA 2: Runtime micro do Quarkus (imagem menor)
FROM quay.io/quarkus/quarkus-micro-image:2.0
WORKDIR /work
COPY --from=build /build/target/*-runner /work/application

EXPOSE 8888
USER 1001

# Execução otimizada para contêiner
ENTRYPOINT ["/work/application", "-Dquarkus.http.host=0.0.0.0"]