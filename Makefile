# Makefile for Keycloak User Storage SPI
IMAGE_ORG ?= harbor.cnapcloud.com/library
IMAGE_REPOSITORY ?= ${IMAGE_ORG}/keycloak-user-storage
IMAGE_TAG ?= g$(shell git rev-parse --short=7 HEAD)
BUILDKIT_ADDR ?= tcp://buildkitd.build.svc:1234
PLATFORMS ?= linux/amd64,linux/arm64

# Gitops variables
GITOPS_REPO := https://github.com/cnapcloud/gitops.git
GITOPS_PATH := tmp/gitops
GIT_BRANCH ?= $(shell git rev-parse --abbrev-ref HEAD)

help: ## print target list
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-30s\033[0m %s\n", $$1, $$2}'

build:
	./gradlew clean build -x test --no-build-cache
	
report: ## make test report and send the result	
	
docker-build: ## Build the Docker image using BuildKit
	@echo "[docker-build] Build the Docker image"
	# Harbor 의 SHA 태그는 불변이라, 같은 커밋을 다시 빌드하면 push 가 거부된다
	@if docker buildx imagetools inspect $(IMAGE_REPOSITORY):$(IMAGE_TAG) >/dev/null 2>&1; then \
		echo "$(IMAGE_REPOSITORY):$(IMAGE_TAG) already exists, skip"; \
	else \
		buildctl --addr $(BUILDKIT_ADDR) build \
		--frontend dockerfile.v0 \
		--opt platform=$(PLATFORMS) \
		--local context=. \
		--local dockerfile=. \
		--output type=image,name=$(IMAGE_REPOSITORY):$(IMAGE_TAG),push=true; \
	fi
	$(MAKE) clean
	
update-tag: ## Update the image tag in GitOps repository
	@echo "[update-tag] Update the image tag in GitOps repo."
	update-tag.sh \
	--repo $(GITOPS_REPO) \
	--branch main \
	--image $(IMAGE_REPOSITORY):$(IMAGE_TAG)

# Build and push multi-arch Docker image to Docker Hub
# make push IMAGE_ORG=cnapcloud IMAGE_TAG=0.0.1
push: ## push to docker hub
	export BUILDX_NO_DEFAULT_ATTESTATIONS=1 && \
	export DOCKER_BUILDKIT=1 && \
	docker buildx build --platform linux/amd64,linux/arm64 -t $(IMAGE_REPOSITORY):$(IMAGE_TAG) --push .

clean: ## Clean up Docker builder cache
	@echo "[clean] Clean up Docker builder cache."
	buildctl --addr $(BUILDKIT_ADDR) prune --all

.PHONY: help build report docker-build-multiarch docker-build docker-build-local docker-push clean