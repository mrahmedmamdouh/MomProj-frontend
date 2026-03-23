# Development Workflow Instructions

This directory contains essential development workflow guidance and tools.

## 📋 **Development Files**

### **[Workflow](./workflow.md)**
Complete development workflow and build processes:
- Build commands for all platforms
- Development environment setup
- Platform-specific build processes
- Debugging commands and tools
- Project structure and organization

### **[Debugging](./debugging.md)**
Comprehensive debugging methodology:
- LoggingHelper framework usage
- Structured debugging approach
- Platform-specific debugging tools
- Error handling and logging standards
- Terminal command safety guidelines

### **[Testing](./testing.md)**
Testing strategy and implementation:
- BaseTest patterns and structure
- Unit testing standards
- Integration testing approaches
- Cross-platform testing strategies
- Quality assurance requirements

## 🎯 **Quick Reference**

### **For Environment Setup**
1. **Start with**: **[Workflow](./workflow.md)** for build environment and commands
2. **Configure**: Development tools and platform-specific requirements
3. **Verify**: Build success across all targets

### **For Debugging Issues**
1. **Primary**: **[Debugging](./debugging.md)** for LoggingHelper methodology
2. **Tools**: **[Workflow](./workflow.md)** for debugging commands
3. **Safety**: Use `get_terminal_last_command()` instead of specific terminal IDs

### **For Quality Assurance**
1. **Standards**: **[Testing](./testing.md)** for test implementation patterns
2. **Verification**: **[Workflow](./workflow.md)** for build verification commands
3. **Coverage**: Ensure comprehensive test coverage across platforms

## ⚙️ **Development Highlights**

### **Build System**
- Gradle-based multi-platform builds
- Platform-specific configurations
- Automated dependency management
- Build verification across all targets

### **Debugging Framework**
- LoggingHelper for structured logging
- Debug-only logging (filtered in production)
- ViewModel-only exception logging
- Comprehensive error handling patterns

### **Testing Strategy**
- BaseTest patterns for consistency
- Platform-specific test implementations
- Integration testing with shared business logic
- Quality gates for production readiness

### **Development Safety**
- Terminal command safety protocols
- Build verification requirements
- Code quality enforcement
- Zero-tolerance rules compliance

---

*These development workflow patterns ensure efficient, safe, and quality-focused development practices.*
